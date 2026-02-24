package com.iot.data.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.iot.common.constant.IotConstant;
import com.iot.data.dto.DeviceOnlineStatusDTO;
import com.iot.data.dto.DeviceStatusEventDTO;
import com.iot.data.service.DeviceOnlineStatusService;
import com.iot.data.service.DeviceService;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.annotation.DirtiesContext;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@SpringBootTest
@DirtiesContext
@EmbeddedKafka(partitions = 1, topics = { "iot.device.status" }, brokerProperties = { "listeners=PLAINTEXT://localhost:9093", "port=9093" })
class DeviceOnlineStatusIntegrationTest {

    @Autowired
    private DeviceOnlineStatusService deviceOnlineStatusService;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private DeviceService deviceService;

    private KafkaTemplate<String, String> kafkaTemplate;

    private static final Long DEVICE_ID = 999L;
    private static final String ONLINE_KEY = IotConstant.Redis.DEVICE_ONLINE_KEY_PREFIX + DEVICE_ID;
    private static final String EVENTS_KEY = IotConstant.Redis.DEVICE_STATUS_EVENTS_KEY_PREFIX + DEVICE_ID;

    @BeforeAll
    static void setUp() {
        System.setProperty("spring.kafka.bootstrap-servers", "localhost:9093");
    }

    @BeforeEach
    void setupKafkaTemplate(EmbeddedKafkaBroker embeddedKafkaBroker) {
        Map<String, Object> producerProps = new HashMap<>(KafkaTestUtils.producerProps(embeddedKafkaBroker));
        producerProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        producerProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        ProducerFactory<String, String> producerFactory = new DefaultKafkaProducerFactory<>(producerProps);
        kafkaTemplate = new KafkaTemplate<>(producerFactory);

        stringRedisTemplate.delete(ONLINE_KEY);
        stringRedisTemplate.delete(EVENTS_KEY);
        stringRedisTemplate.delete(IotConstant.Redis.DEVICE_STATUS_CHECK_LOCK_KEY);
    }

    @Test
    void shouldSetDeviceOnlineAndRetrieveStatus() {
        deviceOnlineStatusService.setOnline(DEVICE_ID);

        DeviceOnlineStatusDTO status = deviceOnlineStatusService.getOnlineStatus(DEVICE_ID);

        assertNotNull(status);
        assertEquals("online", status.getStatus());
        assertNotNull(status.getOnlineTime());
        assertNotNull(status.getLastHeartbeat());
        assertTrue(deviceOnlineStatusService.isOnline(DEVICE_ID));
    }

    @Test
    void shouldUpdateHeartbeatAndKeepOnlineStatus() throws InterruptedException {
        deviceOnlineStatusService.setOnline(DEVICE_ID);
        Long initialHeartbeat = deviceOnlineStatusService.getLastHeartbeat(DEVICE_ID);

        Thread.sleep(100);

        deviceOnlineStatusService.updateHeartbeat(DEVICE_ID);
        Long updatedHeartbeat = deviceOnlineStatusService.getLastHeartbeat(DEVICE_ID);

        assertNotNull(initialHeartbeat);
        assertNotNull(updatedHeartbeat);
        assertTrue(updatedHeartbeat > initialHeartbeat);
        assertTrue(deviceOnlineStatusService.isOnline(DEVICE_ID));
    }

    @Test
    void shouldSetDeviceOfflineAndCalculateDuration() throws InterruptedException {
        deviceOnlineStatusService.setOnline(DEVICE_ID);
        Thread.sleep(1000);
        deviceOnlineStatusService.setOffline(DEVICE_ID, "disconnect");

        DeviceOnlineStatusDTO status = deviceOnlineStatusService.getOnlineStatus(DEVICE_ID);

        assertNotNull(status);
        assertEquals("offline", status.getStatus());
        assertNotNull(status.getOfflineTime());
        assertTrue(status.getOnlineDuration() >= 1);
        assertFalse(deviceOnlineStatusService.isOnline(DEVICE_ID));
    }

    @Test
    void shouldRecordStatusChangeEvents() {
        deviceOnlineStatusService.setOnline(DEVICE_ID);
        deviceOnlineStatusService.setOffline(DEVICE_ID, "timeout");

        List<DeviceStatusEventDTO> history = deviceOnlineStatusService.getStatusHistory(DEVICE_ID, 10);

        assertEquals(2, history.size());
        assertEquals("offline", history.get(0).getStatus());
        assertEquals("timeout", history.get(0).getReason());
        assertEquals("online", history.get(1).getStatus());
        assertEquals("connect", history.get(1).getReason());
    }

    @Test
    void shouldAccumulateOnlineDurationAcrossSessions() throws InterruptedException {
        deviceOnlineStatusService.setOnline(DEVICE_ID);
        Thread.sleep(500);
        deviceOnlineStatusService.setOffline(DEVICE_ID, "disconnect");

        Long firstDuration = deviceOnlineStatusService.getOnlineStatus(DEVICE_ID).getOnlineDuration();

        deviceOnlineStatusService.setOnline(DEVICE_ID);
        Thread.sleep(500);
        deviceOnlineStatusService.setOffline(DEVICE_ID, "disconnect");

        Long secondDuration = deviceOnlineStatusService.getOnlineStatus(DEVICE_ID).getOnlineDuration();

        assertTrue(secondDuration > firstDuration);
    }

    @Test
    void shouldAcquireAndReleaseDistributedLock() {
        boolean acquired = deviceOnlineStatusService.acquireLock();
        assertTrue(acquired);

        boolean secondAcquire = deviceOnlineStatusService.acquireLock();
        assertFalse(secondAcquire);

        deviceOnlineStatusService.releaseLock();

        boolean thirdAcquire = deviceOnlineStatusService.acquireLock();
        assertTrue(thirdAcquire);

        deviceOnlineStatusService.releaseLock();
    }

    @Test
    void shouldGetOnlineDeviceIds() {
        when(deviceService.getAllDeviceIds()).thenReturn(List.of(DEVICE_ID, DEVICE_ID + 1, DEVICE_ID + 2));

        deviceOnlineStatusService.setOnline(DEVICE_ID);
        deviceOnlineStatusService.setOnline(DEVICE_ID + 1);
        deviceOnlineStatusService.setOnline(DEVICE_ID + 2);
        deviceOnlineStatusService.setOffline(DEVICE_ID + 2, "disconnect");

        List<Long> onlineIds = deviceOnlineStatusService.getOnlineDeviceIds();

        assertEquals(2, onlineIds.size());
        assertTrue(onlineIds.contains(DEVICE_ID));
        assertTrue(onlineIds.contains(DEVICE_ID + 1));
        assertFalse(onlineIds.contains(DEVICE_ID + 2));
    }

    @Test
    void shouldCalculateTotalOnlineDurationForOnlineDevice() throws InterruptedException {
        deviceOnlineStatusService.setOnline(DEVICE_ID);
        Thread.sleep(1000);

        long duration = deviceOnlineStatusService.getOnlineDuration(DEVICE_ID);

        assertTrue(duration >= 1);
    }

    @Test
    void shouldReturnZeroDurationForNonExistentDevice() {
        long duration = deviceOnlineStatusService.getOnlineDuration(99999L);

        assertEquals(0L, duration);
    }

    @Test
    void shouldLimitStatusHistorySize() {
        for (int i = 0; i < 150; i++) {
            deviceOnlineStatusService.setOnline(DEVICE_ID);
            deviceOnlineStatusService.setOffline(DEVICE_ID, "test-" + i);
        }

        List<DeviceStatusEventDTO> history = deviceOnlineStatusService.getStatusHistory(DEVICE_ID, 200);

        assertTrue(history.size() <= IotConstant.Redis.STATUS_EVENTS_MAX_SIZE);
    }

    @AfterEach
    void cleanup() {
        stringRedisTemplate.delete(ONLINE_KEY);
        stringRedisTemplate.delete(EVENTS_KEY);
        stringRedisTemplate.delete(IotConstant.Redis.DEVICE_STATUS_CHECK_LOCK_KEY);
    }
}

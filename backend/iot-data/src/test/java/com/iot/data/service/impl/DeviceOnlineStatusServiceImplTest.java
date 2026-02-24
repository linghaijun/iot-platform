package com.iot.data.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.iot.common.constant.IotConstant;
import com.iot.data.dto.DeviceOnlineStatusDTO;
import com.iot.data.dto.DeviceStatusEventDTO;
import com.iot.data.service.DeviceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.ListOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.*;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeviceOnlineStatusServiceImplTest {

    @Mock
    private StringRedisTemplate stringRedisTemplate;

    @Mock
    private DeviceService deviceService;

    @Spy
    private ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private HashOperations<String, Object, Object> hashOperations;

    @Mock
    private ListOperations<String, String> listOperations;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @InjectMocks
    private DeviceOnlineStatusServiceImpl service;

    private static final Long DEVICE_ID = 1L;
    private static final String ONLINE_KEY = IotConstant.Redis.DEVICE_ONLINE_KEY_PREFIX + DEVICE_ID;
    private static final String EVENTS_KEY = IotConstant.Redis.DEVICE_STATUS_EVENTS_KEY_PREFIX + DEVICE_ID;

    @BeforeEach
    void setUp() {
        lenient().when(stringRedisTemplate.opsForHash()).thenReturn(hashOperations);
        lenient().when(stringRedisTemplate.opsForList()).thenReturn(listOperations);
        lenient().when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
    }

    @Test
    void setOnline_shouldStoreStatusInRedis() {
        service.setOnline(DEVICE_ID);

        verify(hashOperations).putAll(eq(ONLINE_KEY), anyMap());
        verify(listOperations).leftPush(eq(EVENTS_KEY), anyString());
        verify(listOperations).trim(eq(EVENTS_KEY), eq(0L), anyLong());
    }

    @Test
    void setOnline_shouldRecordCorrectStatus() {
        Map<String, String> capturedMap = new HashMap<>();
        doAnswer(invocation -> {
            Map<String, String> map = invocation.getArgument(1);
            capturedMap.putAll(map);
            return null;
        }).when(hashOperations).putAll(anyString(), anyMap());

        service.setOnline(DEVICE_ID);

        assertEquals("online", capturedMap.get("status"));
        assertNotNull(capturedMap.get("onlineTime"));
        assertNotNull(capturedMap.get("lastHeartbeat"));
    }

    @Test
    void setOffline_shouldCalculateOnlineDuration() {
        long onlineTime = System.currentTimeMillis() - 60000;
        Map<Object, Object> existingData = new HashMap<>();
        existingData.put("status", "online");
        existingData.put("onlineTime", String.valueOf(onlineTime));
        existingData.put("onlineDuration", "0");
        when(hashOperations.get(ONLINE_KEY, "onlineTime")).thenReturn(String.valueOf(onlineTime));
        when(hashOperations.get(ONLINE_KEY, "onlineDuration")).thenReturn("0");

        service.setOffline(DEVICE_ID, "timeout");

        verify(hashOperations).putAll(eq(ONLINE_KEY), anyMap());
        verify(listOperations).leftPush(eq(EVENTS_KEY), contains("offline"));
    }

    @Test
    void setOffline_shouldAccumulateOnlineDuration() {
        long previousDuration = 3600L;
        long onlineTime = System.currentTimeMillis() - 120000;
        when(hashOperations.get(ONLINE_KEY, "onlineTime")).thenReturn(String.valueOf(onlineTime));
        when(hashOperations.get(ONLINE_KEY, "onlineDuration")).thenReturn(String.valueOf(previousDuration));

        Map<String, String> capturedMap = new HashMap<>();
        doAnswer(invocation -> {
            Map<String, String> map = invocation.getArgument(1);
            capturedMap.putAll(map);
            return null;
        }).when(hashOperations).putAll(anyString(), anyMap());

        service.setOffline(DEVICE_ID, "disconnect");

        long expectedDuration = previousDuration + 120;
        assertEquals(String.valueOf(expectedDuration), capturedMap.get("onlineDuration"));
    }

    @Test
    void updateHeartbeat_shouldUpdateLastHeartbeat() {
        service.updateHeartbeat(DEVICE_ID);

        verify(hashOperations).put(eq(ONLINE_KEY), eq("lastHeartbeat"), anyString());
    }

    @Test
    void getOnlineStatus_shouldReturnNullWhenNotFound() {
        when(hashOperations.entries(ONLINE_KEY)).thenReturn(Collections.emptyMap());

        DeviceOnlineStatusDTO result = service.getOnlineStatus(DEVICE_ID);

        assertNull(result);
    }

    @Test
    void getOnlineStatus_shouldReturnCorrectDTO() {
        long now = System.currentTimeMillis();
        Map<Object, Object> entries = new HashMap<>();
        entries.put("status", "online");
        entries.put("onlineTime", String.valueOf(now - 60000));
        entries.put("lastHeartbeat", String.valueOf(now));
        entries.put("onlineDuration", "3600");
        when(hashOperations.entries(ONLINE_KEY)).thenReturn(entries);

        DeviceOnlineStatusDTO result = service.getOnlineStatus(DEVICE_ID);

        assertNotNull(result);
        assertEquals(DEVICE_ID, result.getDeviceId());
        assertEquals("online", result.getStatus());
        assertEquals(3600L, result.getOnlineDuration());
        assertNotNull(result.getCurrentSessionDuration());
    }

    @Test
    void getOnlineDuration_shouldReturnZeroWhenNotFound() {
        when(hashOperations.entries(ONLINE_KEY)).thenReturn(Collections.emptyMap());

        long duration = service.getOnlineDuration(DEVICE_ID);

        assertEquals(0L, duration);
    }

    @Test
    void getOnlineDuration_shouldReturnCorrectDuration() {
        long now = System.currentTimeMillis();
        Map<Object, Object> entries = new HashMap<>();
        entries.put("status", "offline");
        entries.put("onlineDuration", "3600000");
        when(hashOperations.entries(ONLINE_KEY)).thenReturn(entries);

        long duration = service.getOnlineDuration(DEVICE_ID);

        assertEquals(3600L, duration);
    }

    @Test
    void getStatusHistory_shouldReturnEmptyListWhenNoEvents() {
        when(listOperations.range(EVENTS_KEY, 0, 9)).thenReturn(Collections.emptyList());

        List<DeviceStatusEventDTO> result = service.getStatusHistory(DEVICE_ID, 10);

        assertTrue(result.isEmpty());
    }

    @Test
    void getStatusHistory_shouldReturnEvents() throws Exception {
        DeviceStatusEventDTO event = DeviceStatusEventDTO.builder()
                .timestamp(System.currentTimeMillis())
                .status("online")
                .reason("connect")
                .build();
        String eventJson = objectMapper.writeValueAsString(event);
        when(listOperations.range(EVENTS_KEY, 0, 9)).thenReturn(List.of(eventJson));

        List<DeviceStatusEventDTO> result = service.getStatusHistory(DEVICE_ID, 10);

        assertEquals(1, result.size());
        assertEquals("online", result.get(0).getStatus());
        assertEquals("connect", result.get(0).getReason());
    }

    @Test
    void isOnline_shouldReturnTrueWhenOnline() {
        when(hashOperations.get(ONLINE_KEY, "status")).thenReturn("online");

        boolean result = service.isOnline(DEVICE_ID);

        assertTrue(result);
    }

    @Test
    void isOnline_shouldReturnFalseWhenOffline() {
        when(hashOperations.get(ONLINE_KEY, "status")).thenReturn("offline");

        boolean result = service.isOnline(DEVICE_ID);

        assertFalse(result);
    }

    @Test
    void isOnline_shouldReturnFalseWhenNoData() {
        when(hashOperations.get(ONLINE_KEY, "status")).thenReturn(null);

        boolean result = service.isOnline(DEVICE_ID);

        assertFalse(result);
    }

    @Test
    void getOnlineDeviceIds_shouldReturnOnlyOnlineDevices() {
        List<Long> allDeviceIds = List.of(1L, 2L, 3L);
        when(deviceService.getAllDeviceIds()).thenReturn(allDeviceIds);
        when(hashOperations.get(IotConstant.Redis.DEVICE_ONLINE_KEY_PREFIX + "1", "status")).thenReturn("online");
        when(hashOperations.get(IotConstant.Redis.DEVICE_ONLINE_KEY_PREFIX + "2", "status")).thenReturn("offline");
        when(hashOperations.get(IotConstant.Redis.DEVICE_ONLINE_KEY_PREFIX + "3", "status")).thenReturn("online");

        List<Long> result = service.getOnlineDeviceIds();

        assertEquals(2, result.size());
        assertTrue(result.contains(1L));
        assertTrue(result.contains(3L));
    }

    @Test
    void getLastHeartbeat_shouldReturnTimestamp() {
        long timestamp = System.currentTimeMillis();
        when(hashOperations.get(ONLINE_KEY, "lastHeartbeat")).thenReturn(String.valueOf(timestamp));

        Long result = service.getLastHeartbeat(DEVICE_ID);

        assertEquals(timestamp, result);
    }

    @Test
    void getLastHeartbeat_shouldReturnNullWhenNotFound() {
        when(hashOperations.get(ONLINE_KEY, "lastHeartbeat")).thenReturn(null);

        Long result = service.getLastHeartbeat(DEVICE_ID);

        assertNull(result);
    }

    @Test
    void acquireLock_shouldReturnTrueWhenLockAcquired() {
        when(valueOperations.setIfAbsent(
                eq(IotConstant.Redis.DEVICE_STATUS_CHECK_LOCK_KEY),
                eq("locked"),
                eq(IotConstant.Redis.LOCK_EXPIRE_SECONDS),
                eq(TimeUnit.SECONDS)
        )).thenReturn(true);

        boolean result = service.acquireLock();

        assertTrue(result);
    }

    @Test
    void acquireLock_shouldReturnFalseWhenLockNotAcquired() {
        when(valueOperations.setIfAbsent(
                eq(IotConstant.Redis.DEVICE_STATUS_CHECK_LOCK_KEY),
                eq("locked"),
                eq(IotConstant.Redis.LOCK_EXPIRE_SECONDS),
                eq(TimeUnit.SECONDS)
        )).thenReturn(false);

        boolean result = service.acquireLock();

        assertFalse(result);
    }

    @Test
    void releaseLock_shouldDeleteLockKey() {
        service.releaseLock();

        verify(stringRedisTemplate).delete(IotConstant.Redis.DEVICE_STATUS_CHECK_LOCK_KEY);
    }
}

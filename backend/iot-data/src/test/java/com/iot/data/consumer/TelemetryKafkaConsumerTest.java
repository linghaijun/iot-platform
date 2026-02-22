package com.iot.data.consumer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.iot.common.constant.IotConstant;
import com.iot.data.model.TelemetryData;
import com.iot.data.service.InfluxDBService;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TelemetryKafkaConsumerTest {

    @Mock
    private InfluxDBService influxDBService;

    @Spy
    private ObjectMapper objectMapper = new ObjectMapper();

    @InjectMocks
    private TelemetryKafkaConsumer consumer;

    private List<TelemetryData> testTelemetryList;
    private String testJson;

    @BeforeEach
    void setUp() throws JsonProcessingException {
        testTelemetryList = new ArrayList<>();
        TelemetryData data1 = new TelemetryData();
        data1.setDeviceId("device-001");
        data1.setPointId("temperature");
        data1.setValue(25.5);
        data1.setQuality("good");
        data1.setTimestamp(System.currentTimeMillis());
        testTelemetryList.add(data1);

        TelemetryData data2 = new TelemetryData();
        data2.setDeviceId("device-001");
        data2.setPointId("humidity");
        data2.setValue(60.0);
        data2.setQuality("good");
        data2.setTimestamp(System.currentTimeMillis());
        testTelemetryList.add(data2);

        testJson = objectMapper.writeValueAsString(testTelemetryList);
    }

    @Test
    void consumeTelemetry_shouldProcessValidMessages() {
        List<ConsumerRecord<String, String>> records = new ArrayList<>();
        records.add(new ConsumerRecord<>(IotConstant.Kafka.TOPIC_RAW, 0, 0, "key1", testJson));
        records.add(new ConsumerRecord<>(IotConstant.Kafka.TOPIC_RAW, 0, 1, "key2", testJson));

        doNothing().when(influxDBService).writePoints(anyList());

        assertDoesNotThrow(() -> consumer.consumeTelemetry(records));

        verify(influxDBService, times(1)).writePoints(anyList());
    }

    @Test
    void consumeTelemetry_shouldHandleInvalidJson() {
        List<ConsumerRecord<String, String>> records = new ArrayList<>();
        records.add(new ConsumerRecord<>(IotConstant.Kafka.TOPIC_RAW, 0, 0, "key1", "invalid json"));
        records.add(new ConsumerRecord<>(IotConstant.Kafka.TOPIC_RAW, 0, 1, "key2", testJson));

        doNothing().when(influxDBService).writePoints(anyList());

        assertDoesNotThrow(() -> consumer.consumeTelemetry(records));

        verify(influxDBService, times(1)).writePoints(anyList());
    }

    @Test
    void consumeTelemetry_shouldPropagateInfluxDBError() {
        List<ConsumerRecord<String, String>> records = new ArrayList<>();
        records.add(new ConsumerRecord<>(IotConstant.Kafka.TOPIC_RAW, 0, 0, "key1", testJson));

        doThrow(new RuntimeException("InfluxDB error")).when(influxDBService).writePoints(anyList());

        assertThrows(RuntimeException.class, () -> consumer.consumeTelemetry(records));
    }

    @Test
    void consumeTelemetry_shouldHandleEmptyBatch() {
        List<ConsumerRecord<String, String>> records = new ArrayList<>();

        assertDoesNotThrow(() -> consumer.consumeTelemetry(records));

        verify(influxDBService, never()).writePoints(anyList());
    }

    @Test
    void consumeTelemetry_shouldHandleAllInvalidMessages() {
        List<ConsumerRecord<String, String>> records = new ArrayList<>();
        records.add(new ConsumerRecord<>(IotConstant.Kafka.TOPIC_RAW, 0, 0, "key1", "invalid"));
        records.add(new ConsumerRecord<>(IotConstant.Kafka.TOPIC_RAW, 0, 1, "key2", "also invalid"));

        assertDoesNotThrow(() -> consumer.consumeTelemetry(records));

        verify(influxDBService, never()).writePoints(anyList());
    }
}

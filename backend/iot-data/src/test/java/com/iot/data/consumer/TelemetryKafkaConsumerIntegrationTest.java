package com.iot.data.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.iot.common.constant.IotConstant;
import com.iot.data.model.TelemetryData;
import com.iot.data.service.InfluxDBService;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.annotation.DirtiesContext;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.awaitility.Awaitility.await;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@SpringBootTest
@DirtiesContext
@EmbeddedKafka(partitions = 1, topics = { "iot.raw" }, brokerProperties = { "listeners=PLAINTEXT://localhost:9092", "port=9092" })
class TelemetryKafkaConsumerIntegrationTest {

    @MockBean
    private InfluxDBService influxDBService;

    @Autowired
    private ObjectMapper objectMapper;

    private KafkaTemplate<String, String> kafkaTemplate;

    @BeforeAll
    static void setUp() {
        System.setProperty("spring.kafka.bootstrap-servers", "localhost:9092");
    }

    @BeforeEach
    void setupKafkaTemplate(EmbeddedKafkaBroker embeddedKafkaBroker) {
        Map<String, Object> producerProps = new HashMap<>(KafkaTestUtils.producerProps(embeddedKafkaBroker));
        producerProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        producerProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        ProducerFactory<String, String> producerFactory = new DefaultKafkaProducerFactory<>(producerProps);
        kafkaTemplate = new KafkaTemplate<>(producerFactory);
    }

    @Test
    void shouldConsumeAndWriteToInfluxDB() throws Exception {
        List<TelemetryData> telemetryList = new ArrayList<>();
        TelemetryData data = new TelemetryData();
        data.setDeviceId("device-integration-test");
        data.setPointId("temperature");
        data.setValue(30.0);
        data.setQuality("good");
        data.setTimestamp(System.currentTimeMillis());
        telemetryList.add(data);

        String json = objectMapper.writeValueAsString(telemetryList);

        doNothing().when(influxDBService).writePoints(anyList());

        kafkaTemplate.send(IotConstant.Kafka.TOPIC_RAW, json);

        await().atMost(10, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                verify(influxDBService, atLeastOnce()).writePoints(anyList());
            });
    }

    @Test
    void shouldConsumeBatchMessages() throws Exception {
        doNothing().when(influxDBService).writePoints(anyList());

        for (int i = 0; i < 5; i++) {
            List<TelemetryData> telemetryList = new ArrayList<>();
            TelemetryData data = new TelemetryData();
            data.setDeviceId("device-batch-" + i);
            data.setPointId("sensor");
            data.setValue(i * 10.0);
            data.setQuality("good");
            data.setTimestamp(System.currentTimeMillis());
            telemetryList.add(data);

            String json = objectMapper.writeValueAsString(telemetryList);
            kafkaTemplate.send(IotConstant.Kafka.TOPIC_RAW, json);
        }

        await().atMost(10, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                verify(influxDBService, atLeastOnce()).writePoints(anyList());
            });
    }
}

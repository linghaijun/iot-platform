package com.iot.data.consumer;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.iot.common.constant.IotConstant;
import com.iot.data.model.TelemetryData;
import com.iot.data.service.DeviceShadowService;
import com.iot.data.service.InfluxDBService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class TelemetryKafkaConsumer {

    private final InfluxDBService influxDBService;
    private final DeviceShadowService deviceShadowService;
    private final ObjectMapper objectMapper;

    private final AtomicLong totalProcessed = new AtomicLong(0);
    private final AtomicLong totalFailed = new AtomicLong(0);
    private final AtomicLong lastLogTime = new AtomicLong(System.currentTimeMillis());

    @KafkaListener(
        topics = IotConstant.Kafka.TOPIC_RAW,
        containerFactory = "kafkaListenerContainerFactory"
    )
    public void consumeTelemetry(List<ConsumerRecord<String, String>> records) {
        long startTime = System.currentTimeMillis();
        log.debug("Received batch of {} records from topic {}", records.size(), IotConstant.Kafka.TOPIC_RAW);

        List<TelemetryData> allTelemetryData = new ArrayList<>();
        int parseErrors = 0;

        for (ConsumerRecord<String, String> record : records) {
            try {
                List<TelemetryData> telemetryList = objectMapper.readValue(
                    record.value(),
                    new TypeReference<List<TelemetryData>>() {}
                );
                allTelemetryData.addAll(telemetryList);
            } catch (Exception e) {
                parseErrors++;
                log.error("Failed to parse telemetry data from record at offset {}: {}",
                    record.offset(), e.getMessage());
            }
        }

        if (!allTelemetryData.isEmpty()) {
            try {
                influxDBService.writePoints(allTelemetryData);
                long elapsed = System.currentTimeMillis() - startTime;
                totalProcessed.addAndGet(allTelemetryData.size());
                log.debug("Successfully wrote {} telemetry points to InfluxDB in {}ms", allTelemetryData.size(), elapsed);

                updateDeviceShadows(allTelemetryData);

                logMetrics();
            } catch (Exception e) {
                totalFailed.addAndGet(allTelemetryData.size());
                log.error("Failed to write telemetry data to InfluxDB: {}", e.getMessage());
                throw e;
            }
        }

        if (parseErrors > 0) {
            log.warn("Batch completed with {} parse errors out of {} records", parseErrors, records.size());
        }
    }

    private void updateDeviceShadows(List<TelemetryData> telemetryDataList) {
        Map<Long, Map<String, Object>> shadowUpdates = telemetryDataList.stream()
            .filter(t -> t.getDeviceId() != null && t.getPointId() != null)
            .collect(Collectors.groupingBy(
                t -> Long.parseLong(t.getDeviceId()),
                Collectors.toMap(
                    TelemetryData::getPointId,
                    TelemetryData::getValue,
                    (existing, replacement) -> replacement
                )
            ));

        shadowUpdates.forEach((deviceId, shadowData) -> {
            try {
                Map<String, Object> existingShadow = deviceShadowService.getDeviceShadow(deviceId);
                existingShadow.putAll(shadowData);
                deviceShadowService.updateDeviceShadow(deviceId, existingShadow);
                log.debug("Updated device shadow for device {}: {} points", deviceId, shadowData.size());
            } catch (Exception e) {
                log.error("Failed to update device shadow for device {}: {}", deviceId, e.getMessage());
            }
        });
    }

    private void logMetrics() {
        long now = System.currentTimeMillis();
        long lastLog = lastLogTime.get();
        if (now - lastLog >= 60000) {
            if (lastLogTime.compareAndSet(lastLog, now)) {
                log.info("Consumer metrics - Total processed: {}, Total failed: {}",
                    totalProcessed.get(), totalFailed.get());
            }
        }
    }
}

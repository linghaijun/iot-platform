package com.iot.gateway.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.iot.common.constant.IotConstant;
import com.iot.data.model.TelemetryData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class MqttMessageHandler {
    
    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;
    
    @Autowired
    private DeviceConnectionService deviceConnectionService;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    public void handleTelemetryMessage(String topic, String payload) {
        try {
            String deviceId = extractDeviceId(topic);
            log.info("Received telemetry from device: {}", deviceId);
            
            Map<String, Object> dataMap = objectMapper.readValue(payload, Map.class);
            List<TelemetryData> telemetryList = new ArrayList<>();
            
            for (Map.Entry<String, Object> entry : dataMap.entrySet()) {
                TelemetryData telemetry = new TelemetryData();
                telemetry.setDeviceId(deviceId);
                telemetry.setPointId(entry.getKey());
                telemetry.setValue(entry.getValue());
                telemetry.setQuality(IotConstant.Point.QUALITY_GOOD);
                telemetry.setTimestamp(Instant.now().toEpochMilli());
                telemetryList.add(telemetry);
            }
            
            String kafkaMessage = objectMapper.writeValueAsString(telemetryList);
            kafkaTemplate.send(IotConstant.Kafka.TOPIC_RAW, kafkaMessage);
            
            log.info("Forwarded {} telemetry points to Kafka", telemetryList.size());
            
        } catch (Exception e) {
            log.error("Failed to handle telemetry message", e);
        }
    }
    
    public void handleHeartbeatMessage(String topic, String payload) {
        try {
            String deviceId = extractDeviceId(topic);
            log.info("Received heartbeat from device: {}", deviceId);
            
            deviceConnectionService.updateDeviceOnlineStatus(deviceId, true);
            
            Map<String, Object> heartbeat = new HashMap<>();
            heartbeat.put("deviceId", deviceId);
            heartbeat.put("timestamp", Instant.now().toEpochMilli());
            heartbeat.put("status", "online");
            
            String kafkaMessage = objectMapper.writeValueAsString(heartbeat);
            kafkaTemplate.send(IotConstant.Kafka.TOPIC_PROCESSED, kafkaMessage);
            
        } catch (Exception e) {
            log.error("Failed to handle heartbeat message", e);
        }
    }
    
    public void handleCommandResponse(String topic, String payload) {
        try {
            String deviceId = extractDeviceId(topic);
            log.info("Received command response from device: {}", deviceId);
            
            Map<String, Object> response = objectMapper.readValue(payload, Map.class);
            response.put("deviceId", deviceId);
            response.put("timestamp", Instant.now().toEpochMilli());
            
            log.info("Command response: {}", response);
            
        } catch (Exception e) {
            log.error("Failed to handle command response", e);
        }
    }
    
    private String extractDeviceId(String topic) {
        String[] parts = topic.split("/");
        if (parts.length >= 2) {
            return parts[1];
        }
        return topic;
    }
}

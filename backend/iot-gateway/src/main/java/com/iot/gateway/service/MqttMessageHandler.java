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
            Long deviceId = extractDeviceId(topic);
            log.debug("Received telemetry from device: {}", deviceId);
            
            Map<String, Object> dataMap = objectMapper.readValue(payload, Map.class);
            List<TelemetryData> telemetryList = new ArrayList<>();
            
            for (Map.Entry<String, Object> entry : dataMap.entrySet()) {
                TelemetryData telemetry = new TelemetryData();
                telemetry.setDeviceId(String.valueOf(deviceId));
                telemetry.setPointId(entry.getKey());
                telemetry.setValue(entry.getValue());
                telemetry.setQuality(IotConstant.Point.QUALITY_GOOD);
                telemetry.setTimestamp(Instant.now().toEpochMilli());
                telemetryList.add(telemetry);
            }
            
            String kafkaMessage = objectMapper.writeValueAsString(telemetryList);
            kafkaTemplate.send(IotConstant.Kafka.TOPIC_RAW, kafkaMessage);
            
            log.debug("Forwarded {} telemetry points to Kafka", telemetryList.size());
            
        } catch (Exception e) {
            log.error("Failed to handle telemetry message", e);
        }
    }
    
    public void handleHeartbeatMessage(String topic, String payload) {
        try {
            Long deviceId = extractDeviceId(topic);
            log.debug("Received heartbeat from device: {}", deviceId);
            
            if (!deviceConnectionService.isDeviceOnline(deviceId)) {
                deviceConnectionService.updateDeviceOnlineStatus(deviceId, true);
            } else {
                deviceConnectionService.updateHeartbeat(deviceId);
            }
            
        } catch (Exception e) {
            log.error("Failed to handle heartbeat message", e);
        }
    }
    
    public void handleCommandResponse(String topic, String payload) {
        try {
            Long deviceId = extractDeviceId(topic);
            log.info("Received command response from device: {}", deviceId);
            
            Map<String, Object> response = objectMapper.readValue(payload, Map.class);
            response.put("deviceId", deviceId);
            response.put("timestamp", Instant.now().toEpochMilli());
            
            log.info("Command response: {}", response);
            
        } catch (Exception e) {
            log.error("Failed to handle command response", e);
        }
    }
    
    private Long extractDeviceId(String topic) {
        String[] parts = topic.split("/");
        if (parts.length >= 2) {
            try {
                return Long.parseLong(parts[1]);
            } catch (NumberFormatException e) {
                log.warn("Invalid device ID in topic: {}", topic);
                return null;
            }
        }
        return null;
    }
}

package com.iot.simulator.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.iot.simulator.entity.SimulatedDevice;
import com.iot.simulator.entity.SimulatedPoint;
import com.iot.simulator.generator.ValueGenerator;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Service
public class MqttDataPublisher {
    
    @Autowired
    private MqttClient mqttClient;
    
    @Autowired
    private ValueGenerator valueGenerator;
    
    @Autowired
    private DeviceManagerService deviceManagerService;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    private final AtomicLong totalDataPointsGenerated = new AtomicLong(0);
    
    @Value("${simulator.mqtt.topic-prefix:iot}")
    private String topicPrefix;
    
    @Value("${simulator.mqtt.qos:1}")
    private int qos;
    
    @Value("${simulator.mock-mode:true}")
    private boolean mockMode;
    
    public void publishTelemetry(SimulatedDevice device) {
        publishTelemetry(device, valueGenerator);
    }
    
    public void publishTelemetry(SimulatedDevice device, ValueGenerator generator) {
        if (device.getStatus() == SimulatedDevice.DeviceStatus.OFFLINE) {
            return;
        }
        
        try {
            Map<String, Object> telemetryData = new HashMap<>();
            
            for (SimulatedPoint point : device.getPoints()) {
                Object value = generator.generateValue(point);
                point.setCurrentValue(value);
                telemetryData.put(point.getPointId(), value);
            }
            
            telemetryData.put("timestamp", Instant.now().toEpochMilli());
            telemetryData.put("quality", "good");
            
            String payload = objectMapper.writeValueAsString(telemetryData);
            String topic = buildTelemetryTopic(device.getDeviceId());
            
            if (mockMode || mqttClient == null || !mqttClient.isConnected()) {
                log.debug("[Mock Mode] Publishing to topic {}: {}", topic, payload);
            } else {
                MqttMessage message = new MqttMessage(payload.getBytes());
                message.setQos(qos);
                message.setRetained(false);
                mqttClient.publish(topic, message);
                log.debug("Published telemetry to topic: {}", topic);
            }
            
            totalDataPointsGenerated.addAndGet(device.getPoints().size());
            
        } catch (Exception e) {
            log.error("Failed to publish telemetry for device: {}", device.getDeviceId(), e);
        }
    }
    
    public void publishHeartbeat(SimulatedDevice device) {
        if (device.getStatus() == SimulatedDevice.DeviceStatus.OFFLINE) {
            return;
        }
        
        try {
            Map<String, Object> heartbeatData = new HashMap<>();
            heartbeatData.put("deviceId", device.getDeviceId());
            heartbeatData.put("deviceCode", device.getDeviceCode());
            heartbeatData.put("status", device.getStatus().name().toLowerCase());
            heartbeatData.put("timestamp", Instant.now().toEpochMilli());
            
            String payload = objectMapper.writeValueAsString(heartbeatData);
            String topic = buildHeartbeatTopic(device.getDeviceId());
            
            if (mockMode || mqttClient == null || !mqttClient.isConnected()) {
                log.debug("[Mock Mode] Publishing heartbeat to topic {}: {}", topic, payload);
            } else {
                MqttMessage message = new MqttMessage(payload.getBytes());
                message.setQos(qos);
                mqttClient.publish(topic, message);
                log.debug("Published heartbeat to topic: {}", topic);
            }
            
        } catch (Exception e) {
            log.error("Failed to publish heartbeat for device: {}", device.getDeviceId(), e);
        }
    }
    
    public void publishOfflineEvent(SimulatedDevice device) {
        try {
            Map<String, Object> eventData = new HashMap<>();
            eventData.put("deviceId", device.getDeviceId());
            eventData.put("event", "offline");
            eventData.put("timestamp", Instant.now().toEpochMilli());
            
            String payload = objectMapper.writeValueAsString(eventData);
            String topic = buildEventTopic(device.getDeviceId());
            
            if (mockMode || mqttClient == null || !mqttClient.isConnected()) {
                log.info("[Mock Mode] Publishing offline event to topic {}: {}", topic, payload);
            } else {
                MqttMessage message = new MqttMessage(payload.getBytes());
                message.setQos(qos);
                mqttClient.publish(topic, message);
                log.info("Published offline event to topic: {}", topic);
            }
            
        } catch (Exception e) {
            log.error("Failed to publish offline event for device: {}", device.getDeviceId(), e);
        }
    }
    
    public void publishAlertEvent(SimulatedDevice device, String alertType, String message) {
        try {
            Map<String, Object> eventData = new HashMap<>();
            eventData.put("deviceId", device.getDeviceId());
            eventData.put("event", "alert");
            eventData.put("alertType", alertType);
            eventData.put("message", message);
            eventData.put("timestamp", Instant.now().toEpochMilli());
            
            String payload = objectMapper.writeValueAsString(eventData);
            String topic = buildEventTopic(device.getDeviceId());
            
            if (mockMode || mqttClient == null || !mqttClient.isConnected()) {
                log.info("[Mock Mode] Publishing alert event to topic {}: {}", topic, payload);
            } else {
                MqttMessage messageObj = new MqttMessage(payload.getBytes());
                messageObj.setQos(qos);
                mqttClient.publish(topic, messageObj);
                log.info("Published alert event to topic: {}", topic);
            }
            
        } catch (Exception e) {
            log.error("Failed to publish alert event for device: {}", device.getDeviceId(), e);
        }
    }
    
    private String buildTelemetryTopic(String deviceId) {
        return topicPrefix + "/" + deviceId + "/telemetry";
    }
    
    private String buildHeartbeatTopic(String deviceId) {
        return topicPrefix + "/" + deviceId + "/heartbeat";
    }
    
    private String buildEventTopic(String deviceId) {
        return topicPrefix + "/" + deviceId + "/event";
    }
    
    public long getTotalDataPointsGenerated() {
        return totalDataPointsGenerated.get();
    }
    
    public void resetCounter() {
        totalDataPointsGenerated.set(0);
    }
}

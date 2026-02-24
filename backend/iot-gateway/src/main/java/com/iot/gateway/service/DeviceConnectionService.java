package com.iot.gateway.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.iot.common.constant.IotConstant;
import com.iot.device.entity.Device;
import com.iot.device.service.DeviceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class DeviceConnectionService {
    
    private final DeviceService deviceService;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Map<Long, ConnectionInfo> onlineDevices = new ConcurrentHashMap<>();
    
    public void deviceConnected(Long deviceId) {
        Device device = deviceService.getById(deviceId);
        if (device == null) {
            log.warn("Device not found for id: {}", deviceId);
            return;
        }
        
        String deviceCode = device.getDeviceCode();
        log.info("Device connected: {} (ID: {})", deviceCode, deviceId);
        onlineDevices.put(deviceId, new ConnectionInfo(deviceId, deviceCode, System.currentTimeMillis()));
        
        publishStatusToKafka(deviceId, deviceCode, "online", "connect");
    }
    
    public void deviceDisconnected(Long deviceId) {
        Device device = deviceService.getById(deviceId);
        if (device == null) {
            log.warn("Device not found for id: {}", deviceId);
            return;
        }
        
        String deviceCode = device.getDeviceCode();
        log.info("Device disconnected: {} (ID: {})", deviceCode, deviceId);
        onlineDevices.remove(deviceId);
        
        publishStatusToKafka(deviceId, deviceCode, "offline", "disconnect");
    }
    
    public boolean isDeviceOnline(Long deviceId) {
        return onlineDevices.containsKey(deviceId);
    }
    
    public void updateDeviceOnlineStatus(Long deviceId, boolean online) {
        if (online) {
            deviceConnected(deviceId);
        } else {
            deviceDisconnected(deviceId);
        }
    }
    
    public void updateHeartbeat(Long deviceId) {
        ConnectionInfo info = onlineDevices.get(deviceId);
        if (info != null) {
            info.setLastHeartbeat(System.currentTimeMillis());
        }
        
        Device device = deviceService.getById(deviceId);
        String deviceCode = device != null ? device.getDeviceCode() : String.valueOf(deviceId);
        
        publishStatusToKafka(deviceId, deviceCode, "online", "heartbeat");
    }
    
    private void publishStatusToKafka(Long deviceId, String deviceCode, String status, String reason) {
        try {
            Map<String, Object> statusMessage = new HashMap<>();
            statusMessage.put("deviceId", deviceId);
            statusMessage.put("deviceCode", deviceCode);
            statusMessage.put("status", status);
            statusMessage.put("reason", reason);
            statusMessage.put("timestamp", Instant.now().toEpochMilli());
            
            String message = objectMapper.writeValueAsString(statusMessage);
            
            kafkaTemplate.send(IotConstant.Kafka.TOPIC_DEVICE_STATUS, String.valueOf(deviceId), message);
            log.info("Published device status to Kafka: deviceId={}, deviceCode={}, status={}", deviceId, deviceCode, status);
        } catch (Exception e) {
            log.error("Failed to publish device status to Kafka: deviceId={}", deviceId, e);
        }
    }
    
    private static class ConnectionInfo {
        private final Long deviceId;
        private final String deviceCode;
        private final long connectTime;
        private long lastHeartbeat;
        
        public ConnectionInfo(Long deviceId, String deviceCode, long connectTime) {
            this.deviceId = deviceId;
            this.deviceCode = deviceCode;
            this.connectTime = connectTime;
            this.lastHeartbeat = connectTime;
        }
        
        public Long getDeviceId() { return deviceId; }
        public String getDeviceCode() { return deviceCode; }
        public long getConnectTime() { return connectTime; }
        public long getLastHeartbeat() { return lastHeartbeat; }
        public void setLastHeartbeat(long lastHeartbeat) { this.lastHeartbeat = lastHeartbeat; }
    }
}

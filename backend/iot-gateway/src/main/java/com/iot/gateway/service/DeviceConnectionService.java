package com.iot.gateway.service;

import com.iot.device.service.DeviceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class DeviceConnectionService {
    
    private final DeviceService deviceService;
    private final Map<String, ConnectionInfo> onlineDevices = new ConcurrentHashMap<>();
    
    public DeviceConnectionService(DeviceService deviceService) {
        this.deviceService = deviceService;
    }
    
    public void deviceConnected(String deviceId) {
        log.info("Device connected: {}", deviceId);
        onlineDevices.put(deviceId, new ConnectionInfo(deviceId, System.currentTimeMillis()));
        deviceService.updateDeviceStatus(getDeviceIdByCode(deviceId), "Online");
    }
    
    public void deviceDisconnected(String deviceId) {
        log.info("Device disconnected: {}", deviceId);
        onlineDevices.remove(deviceId);
        deviceService.updateDeviceStatus(getDeviceIdByCode(deviceId), "Offline");
    }
    
    public boolean isDeviceOnline(String deviceId) {
        return onlineDevices.containsKey(deviceId);
    }
    
    public void updateDeviceOnlineStatus(String deviceId, boolean online) {
        if (online) {
            deviceConnected(deviceId);
        } else {
            deviceDisconnected(deviceId);
        }
    }
    
    public void updateHeartbeat(String deviceId) {
        ConnectionInfo info = onlineDevices.get(deviceId);
        if (info != null) {
            info.setLastHeartbeat(System.currentTimeMillis());
        }
    }
    
    private Long getDeviceIdByCode(String deviceCode) {
        var device = deviceService.getByDeviceCode(deviceCode);
        return device != null ? device.getId() : null;
    }
    
    private static class ConnectionInfo {
        private final String deviceId;
        private final long connectTime;
        private long lastHeartbeat;
        
        public ConnectionInfo(String deviceId, long connectTime) {
            this.deviceId = deviceId;
            this.connectTime = connectTime;
            this.lastHeartbeat = connectTime;
        }
        
        public String getDeviceId() { return deviceId; }
        public long getConnectTime() { return connectTime; }
        public long getLastHeartbeat() { return lastHeartbeat; }
        public void setLastHeartbeat(long lastHeartbeat) { this.lastHeartbeat = lastHeartbeat; }
    }
}

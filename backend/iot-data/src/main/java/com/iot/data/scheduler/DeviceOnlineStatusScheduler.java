package com.iot.data.scheduler;

import com.iot.common.constant.IotConstant;
import com.iot.data.config.DeviceHeartbeatProperties;
import com.iot.data.service.DeviceOnlineStatusService;
import com.iot.data.service.DeviceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DeviceOnlineStatusScheduler {

    private final DeviceOnlineStatusService deviceOnlineStatusService;
    private final DeviceService deviceService;
    private final DeviceHeartbeatProperties heartbeatProperties;

    @Scheduled(
        fixedRateString = "${device.heartbeat.check-interval-ms:30000}",
        initialDelay = 30000
    )
    public void checkDeviceOnlineStatus() {
        if (!deviceOnlineStatusService.acquireLock()) {
            log.debug("Another instance is already checking device status, skipping...");
            return;
        }
        
        try {
            doCheck();
        } finally {
            deviceOnlineStatusService.releaseLock();
        }
    }

    private void doCheck() {
        long timeoutMillis = heartbeatProperties.getTimeoutMillis();
        long now = System.currentTimeMillis();
        
        List<Long> onlineDeviceIds = deviceOnlineStatusService.getOnlineDeviceIds();
        log.debug("Checking {} online devices for timeout", onlineDeviceIds.size());
        
        int timeoutCount = 0;
        
        for (Long deviceId : onlineDeviceIds) {
            Long lastHeartbeat = deviceOnlineStatusService.getLastHeartbeat(deviceId);
            
            if (lastHeartbeat != null && (now - lastHeartbeat) > timeoutMillis) {
                try {
                    deviceOnlineStatusService.setOffline(deviceId, "timeout");
                    deviceService.updateDeviceStatus(deviceId, IotConstant.Device.STATUS_OFFLINE);
                    
                    timeoutCount++;
                    log.info("Device {} marked as offline due to timeout (last heartbeat: {}ms ago)", 
                            deviceId, now - lastHeartbeat);
                } catch (Exception e) {
                    log.error("Failed to mark device {} as offline", deviceId, e);
                }
            }
        }
        
        if (timeoutCount > 0) {
            log.info("Total {} devices marked as offline due to timeout", timeoutCount);
        }
    }
}

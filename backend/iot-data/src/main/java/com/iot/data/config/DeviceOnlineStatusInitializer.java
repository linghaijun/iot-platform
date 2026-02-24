package com.iot.data.config;

import com.iot.data.service.DeviceOnlineStatusService;
import com.iot.data.service.DeviceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DeviceOnlineStatusInitializer implements ApplicationRunner {

    private final DeviceService deviceService;
    private final DeviceOnlineStatusService deviceOnlineStatusService;

    @Override
    public void run(ApplicationArguments args) {
        log.info("Starting device online status synchronization...");
        
        List<Long> onlineDeviceIds = deviceService.getOnlineDeviceIdsFromDb();
        
        int syncCount = 0;
        for (Long deviceId : onlineDeviceIds) {
            if (!deviceOnlineStatusService.isOnline(deviceId)) {
                deviceOnlineStatusService.setOnline(deviceId);
                syncCount++;
            }
        }
        
        log.info("Device online status synchronization completed. Synced {} devices from database to Redis.", syncCount);
    }
}

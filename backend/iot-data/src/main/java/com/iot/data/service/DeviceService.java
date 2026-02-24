package com.iot.data.service;

import java.util.List;

public interface DeviceService {

    boolean updateDeviceStatus(Long deviceId, String status);
    
    boolean updateLastSeenTime(Long deviceId);
    
    List<Long> getAllDeviceIds();
    
    List<Long> getOnlineDeviceIdsFromDb();
}

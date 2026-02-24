package com.iot.data.service;

import com.iot.data.dto.DeviceOnlineStatusDTO;
import com.iot.data.dto.DeviceStatusEventDTO;

import java.util.List;

public interface DeviceOnlineStatusService {
    
    void setOnline(Long deviceId);
    
    void setOffline(Long deviceId, String reason);
    
    void updateHeartbeat(Long deviceId);
    
    DeviceOnlineStatusDTO getOnlineStatus(Long deviceId);
    
    long getOnlineDuration(Long deviceId);
    
    List<DeviceStatusEventDTO> getStatusHistory(Long deviceId, int limit);
    
    boolean isOnline(Long deviceId);
    
    List<Long> getOnlineDeviceIds();
    
    Long getLastHeartbeat(Long deviceId);
    
    boolean acquireLock();
    
    void releaseLock();
}

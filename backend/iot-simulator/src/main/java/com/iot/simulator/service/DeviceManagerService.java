package com.iot.simulator.service;

import com.iot.simulator.dto.RealDeviceDTO;
import com.iot.simulator.dto.SimulatorConfigRequest;
import com.iot.simulator.entity.SimulatedDevice;
import java.util.List;
import java.util.Optional;

public interface DeviceManagerService {
    
    void initializeDevices(int deviceCount, Long deviceTypeId, List<SimulatorConfigRequest.PointConfig> pointConfigs);
    
    void initializeDevicesWithRealNames(int deviceCount, Long deviceTypeId, List<SimulatorConfigRequest.PointConfig> pointConfigs, List<Long> realDeviceIds);
    
    List<SimulatedDevice> getAllDevices();
    
    Optional<SimulatedDevice> getDevice(String deviceId);
    
    void setDeviceOnline(String deviceId, boolean online);
    
    void setDeviceOffline(String deviceId, boolean offline);
    
    void setDeviceAlert(String deviceId, boolean alert);
    
    void updateDeviceStatus(String deviceId, SimulatedDevice.DeviceStatus status);
    
    void clearAllDevices();
    
    int getActiveDeviceCount();
}

package com.iot.device.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.iot.device.dto.DeviceLocationDTO;
import com.iot.device.dto.DevicePositionDTO;
import com.iot.device.dto.DeviceStatisticsDTO;
import com.iot.device.dto.HouseViewDeviceDTO;
import com.iot.device.dto.RegionStatisticsDTO;
import com.iot.device.entity.Device;

import java.time.LocalDateTime;
import java.util.List;

public interface DeviceService extends IService<Device> {
    
    IPage<Device> pageDevice(int pageNum, int pageSize, String deviceName, String deviceCode, String status, Long groupId);
    
    Device getByDeviceCode(String deviceCode);
    
    Device getByApiKey(String apiKey);
    
    Device getByMqttUsername(String mqttUsername);
    
    boolean createDevice(Device device);
    
    boolean updateDevice(Device device);
    
    boolean deleteDevice(Long id);
    
    boolean updateDeviceStatus(Long id, String status);
    
    boolean updateLastSeenTime(Long id, LocalDateTime lastSeenTime);
    
    boolean validateApiKey(String deviceCode, String apiKey);
    
    DeviceStatisticsDTO getDeviceStatistics();
    
    List<DeviceLocationDTO> getDeviceLocations();
    
    List<RegionStatisticsDTO> getRegionStatistics();
    
    boolean updateDevicePosition(Long id, DevicePositionDTO position);
    
    boolean updateHouseDisplay(Long id, Boolean showInHouse);
    
    List<HouseViewDeviceDTO> getHouseViewDevices();
}

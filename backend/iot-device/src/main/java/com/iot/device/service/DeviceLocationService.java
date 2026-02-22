package com.iot.device.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.iot.device.entity.DeviceLocation;

public interface DeviceLocationService extends IService<DeviceLocation> {
    
    IPage<DeviceLocation> pageDeviceLocation(int pageNum, int pageSize, String region, String building);
    
    boolean createDeviceLocation(DeviceLocation deviceLocation);
    
    boolean updateDeviceLocation(DeviceLocation deviceLocation);
    
    boolean deleteDeviceLocation(Long id);
}

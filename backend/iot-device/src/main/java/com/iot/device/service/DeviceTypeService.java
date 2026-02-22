package com.iot.device.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.iot.device.entity.DeviceType;

public interface DeviceTypeService extends IService<DeviceType> {
    
    IPage<DeviceType> pageDeviceType(int pageNum, int pageSize, String typeName, String typeCode);
    
    DeviceType getByTypeCode(String typeCode);
    
    boolean createDeviceType(DeviceType deviceType);
    
    boolean updateDeviceType(DeviceType deviceType);
    
    boolean deleteDeviceType(Long id);
}

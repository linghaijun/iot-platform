package com.iot.device.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.iot.device.entity.DeviceGroup;

import java.util.List;

public interface DeviceGroupService extends IService<DeviceGroup> {
    
    IPage<DeviceGroup> pageDeviceGroup(int pageNum, int pageSize, String groupName);
    
    List<DeviceGroup> listByParentId(Long parentId);
    
    List<DeviceGroup> tree();
    
    boolean createDeviceGroup(DeviceGroup deviceGroup);
    
    boolean updateDeviceGroup(DeviceGroup deviceGroup);
    
    boolean deleteDeviceGroup(Long id);
}

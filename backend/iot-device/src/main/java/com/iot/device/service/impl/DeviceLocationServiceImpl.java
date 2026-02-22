package com.iot.device.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.iot.common.exception.BusinessException;
import com.iot.device.entity.DeviceLocation;
import com.iot.device.entity.Device;
import com.iot.device.mapper.DeviceLocationMapper;
import com.iot.device.mapper.DeviceMapper;
import com.iot.device.service.DeviceLocationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class DeviceLocationServiceImpl extends ServiceImpl<DeviceLocationMapper, DeviceLocation> implements DeviceLocationService {
    
    @Autowired
    private DeviceMapper deviceMapper;
    
    @Override
    public IPage<DeviceLocation> pageDeviceLocation(int pageNum, int pageSize, String region, String building) {
        Page<DeviceLocation> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<DeviceLocation> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(region), DeviceLocation::getRegion, region)
               .like(StringUtils.hasText(building), DeviceLocation::getBuilding, building)
               .orderByDesc(DeviceLocation::getCreateTime);
        return page(page, wrapper);
    }
    
    @Override
    public boolean createDeviceLocation(DeviceLocation deviceLocation) {
        return save(deviceLocation);
    }
    
    @Override
    public boolean updateDeviceLocation(DeviceLocation deviceLocation) {
        DeviceLocation existing = getById(deviceLocation.getId());
        if (existing == null) {
            throw new BusinessException("位置不存在");
        }
        return updateById(deviceLocation);
    }
    
    @Override
    public boolean deleteDeviceLocation(Long id) {
        DeviceLocation location = getById(id);
        if (location == null) {
            throw new BusinessException("位置不存在");
        }
        long deviceCount = deviceMapper.selectCount(new LambdaQueryWrapper<Device>().eq(Device::getLocationId, id));
        if (deviceCount > 0) {
            throw new BusinessException("该位置下存在设备，无法删除");
        }
        return removeById(id);
    }
}

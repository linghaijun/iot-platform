package com.iot.device.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.iot.common.exception.BusinessException;
import com.iot.device.entity.DeviceType;
import com.iot.device.entity.Device;
import com.iot.device.mapper.DeviceTypeMapper;
import com.iot.device.mapper.DeviceMapper;
import com.iot.device.service.DeviceTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class DeviceTypeServiceImpl extends ServiceImpl<DeviceTypeMapper, DeviceType> implements DeviceTypeService {
    
    @Autowired
    private DeviceMapper deviceMapper;
    
    @Override
    public IPage<DeviceType> pageDeviceType(int pageNum, int pageSize, String typeName, String typeCode) {
        Page<DeviceType> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<DeviceType> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(typeName), DeviceType::getTypeName, typeName)
               .eq(StringUtils.hasText(typeCode), DeviceType::getTypeCode, typeCode)
               .orderByDesc(DeviceType::getCreateTime);
        return page(page, wrapper);
    }
    
    @Override
    public DeviceType getByTypeCode(String typeCode) {
        return getOne(new LambdaQueryWrapper<DeviceType>().eq(DeviceType::getTypeCode, typeCode));
    }
    
    @Override
    public boolean createDeviceType(DeviceType deviceType) {
        DeviceType existing = getByTypeCode(deviceType.getTypeCode());
        if (existing != null) {
            throw new BusinessException("类型编码已存在");
        }
        return save(deviceType);
    }
    
    @Override
    public boolean updateDeviceType(DeviceType deviceType) {
        DeviceType existing = getById(deviceType.getId());
        if (existing == null) {
            throw new BusinessException("设备类型不存在");
        }
        if (!existing.getTypeCode().equals(deviceType.getTypeCode())) {
            DeviceType duplicate = getByTypeCode(deviceType.getTypeCode());
            if (duplicate != null) {
                throw new BusinessException("类型编码已存在");
            }
        }
        return updateById(deviceType);
    }
    
    @Override
    public boolean deleteDeviceType(Long id) {
        DeviceType deviceType = getById(id);
        if (deviceType == null) {
            throw new BusinessException("设备类型不存在");
        }
        long deviceCount = deviceMapper.selectCount(new LambdaQueryWrapper<Device>()
                .eq(Device::getDeviceTypeId, id));
        if (deviceCount > 0) {
            throw new BusinessException("该类型下存在设备，无法删除");
        }
        return removeById(id);
    }
}

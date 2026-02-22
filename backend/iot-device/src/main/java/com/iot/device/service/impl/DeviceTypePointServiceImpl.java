package com.iot.device.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.iot.common.exception.BusinessException;
import com.iot.common.constant.IotConstant;
import com.iot.device.entity.DeviceTypePoint;
import com.iot.device.mapper.DeviceTypePointMapper;
import com.iot.device.service.DeviceTypePointService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DeviceTypePointServiceImpl implements DeviceTypePointService {

    private static final Set<String> VALID_DATA_TYPES = Arrays.stream(new String[]{
        IotConstant.Point.DATA_TYPE_INTEGER,
        IotConstant.Point.DATA_TYPE_FLOAT,
        IotConstant.Point.DATA_TYPE_BOOLEAN,
        IotConstant.Point.DATA_TYPE_STRING
    }).collect(Collectors.toSet());

    private static final Set<String> VALID_ACCESS_MODES = Arrays.stream(new String[]{
        IotConstant.Point.ACCESS_READ,
        IotConstant.Point.ACCESS_WRITE,
        IotConstant.Point.ACCESS_READ_WRITE
    }).collect(Collectors.toSet());

    private final DeviceTypePointMapper deviceTypePointMapper;

    @Override
    public List<DeviceTypePoint> listByDeviceTypeId(Long deviceTypeId) {
        if (deviceTypeId == null) {
            return List.of();
        }
        return deviceTypePointMapper.selectByDeviceTypeId(deviceTypeId);
    }

    @Override
    public IPage<DeviceTypePoint> pageDeviceTypePoint(int pageNum, int pageSize, Long deviceTypeId, String pointName) {
        Page<DeviceTypePoint> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<DeviceTypePoint> wrapper = new LambdaQueryWrapper<>();
        
        if (deviceTypeId != null) {
            wrapper.eq(DeviceTypePoint::getDeviceTypeId, deviceTypeId);
        }
        if (StringUtils.hasText(pointName)) {
            wrapper.like(DeviceTypePoint::getPointName, pointName);
        }
        wrapper.orderByAsc(DeviceTypePoint::getId);
        
        return deviceTypePointMapper.selectPage(page, wrapper);
    }

    @Override
    public DeviceTypePoint getById(Long id) {
        return deviceTypePointMapper.selectById(id);
    }

    @Override
    public boolean createDeviceTypePoint(DeviceTypePoint deviceTypePoint) {
        if (!VALID_DATA_TYPES.contains(deviceTypePoint.getDataType())) {
            throw new BusinessException("无效的数据类型: " + deviceTypePoint.getDataType());
        }
        if (!VALID_ACCESS_MODES.contains(deviceTypePoint.getAccessMode())) {
            deviceTypePoint.setAccessMode(IotConstant.Point.ACCESS_READ);
        }

        LambdaQueryWrapper<DeviceTypePoint> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DeviceTypePoint::getDeviceTypeId, deviceTypePoint.getDeviceTypeId())
               .eq(DeviceTypePoint::getPointIdentifier, deviceTypePoint.getPointIdentifier());
        if (deviceTypePointMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("测点标识符已存在");
        }

        return deviceTypePointMapper.insert(deviceTypePoint) > 0;
    }

    @Override
    public boolean updateDeviceTypePoint(DeviceTypePoint deviceTypePoint) {
        DeviceTypePoint existing = getById(deviceTypePoint.getId());
        if (existing == null) {
            throw new BusinessException("测点配置不存在");
        }

        if (!VALID_DATA_TYPES.contains(deviceTypePoint.getDataType())) {
            throw new BusinessException("无效的数据类型: " + deviceTypePoint.getDataType());
        }
        if (!VALID_ACCESS_MODES.contains(deviceTypePoint.getAccessMode())) {
            deviceTypePoint.setAccessMode(IotConstant.Point.ACCESS_READ);
        }

        return deviceTypePointMapper.updateById(deviceTypePoint) > 0;
    }

    @Override
    public boolean deleteDeviceTypePoint(Long id) {
        DeviceTypePoint point = getById(id);
        if (point == null) {
            throw new BusinessException("测点配置不存在");
        }
        return deviceTypePointMapper.deleteById(id) > 0;
    }

    @Override
    public boolean validateDataType(String dataType, Object value) {
        if (value == null) return true;

        try {
            switch (dataType) {
                case IotConstant.Point.DATA_TYPE_INTEGER:
                    Integer.parseInt(value.toString());
                    break;
                case IotConstant.Point.DATA_TYPE_FLOAT:
                    Double.parseDouble(value.toString());
                    break;
                case IotConstant.Point.DATA_TYPE_BOOLEAN:
                    Boolean.parseBoolean(value.toString());
                    break;
                case IotConstant.Point.DATA_TYPE_STRING:
                    break;
                default:
                    return false;
            }
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    @Override
    public boolean hasReadAccess(DeviceTypePoint point) {
        return IotConstant.Point.ACCESS_READ.equals(point.getAccessMode()) ||
               IotConstant.Point.ACCESS_READ_WRITE.equals(point.getAccessMode());
    }

    @Override
    public boolean hasWriteAccess(DeviceTypePoint point) {
        return IotConstant.Point.ACCESS_WRITE.equals(point.getAccessMode()) ||
               IotConstant.Point.ACCESS_READ_WRITE.equals(point.getAccessMode());
    }
}

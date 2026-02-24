package com.iot.device.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.iot.common.exception.BusinessException;
import com.iot.common.constant.IotConstant;
import com.iot.device.dto.PointChartConfigDTO;
import com.iot.device.dto.PointDisplayConfigDTO;
import com.iot.device.entity.DevicePoint;
import com.iot.device.mapper.DevicePointMapper;
import com.iot.device.service.DevicePointService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DevicePointServiceImpl extends ServiceImpl<DevicePointMapper, DevicePoint> implements DevicePointService {
    
    private static final Set<String> VALID_DATA_TYPES = Set.of(
        IotConstant.Point.DATA_TYPE_INTEGER,
        IotConstant.Point.DATA_TYPE_FLOAT,
        IotConstant.Point.DATA_TYPE_BOOLEAN,
        IotConstant.Point.DATA_TYPE_STRING
    );
    
    @Override
    public IPage<DevicePoint> pageDevicePoint(int pageNum, int pageSize, Long deviceId, String pointIdentifier) {
        Page<DevicePoint> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<DevicePoint> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(deviceId != null, DevicePoint::getDeviceId, deviceId)
               .like(StringUtils.hasText(pointIdentifier), DevicePoint::getPointIdentifier, pointIdentifier)
               .orderByDesc(DevicePoint::getCreateTime);
        return page(page, wrapper);
    }
    
    @Override
    public List<DevicePoint> listByDeviceId(Long deviceId) {
        return list(new LambdaQueryWrapper<DevicePoint>()
                .eq(DevicePoint::getDeviceId, deviceId)
                .orderByAsc(DevicePoint::getId));
    }
    
    @Override
    public DevicePoint getByDeviceAndPoint(Long deviceId, String pointIdentifier) {
        return getOne(new LambdaQueryWrapper<DevicePoint>()
                .eq(DevicePoint::getDeviceId, deviceId)
                .eq(DevicePoint::getPointIdentifier, pointIdentifier));
    }
    
    @Override
    public boolean createDevicePoint(DevicePoint devicePoint) {
        if (!VALID_DATA_TYPES.contains(devicePoint.getDataType())) {
            throw new BusinessException("无效的数据类型: " + devicePoint.getDataType());
        }
        
        DevicePoint existing = getByDeviceAndPoint(devicePoint.getDeviceId(), devicePoint.getPointIdentifier());
        if (existing != null) {
            throw new BusinessException("该设备已存在此测点");
        }
        
        return save(devicePoint);
    }
    
    @Override
    public boolean updateDevicePoint(DevicePoint devicePoint) {
        DevicePoint existing = getById(devicePoint.getId());
        if (existing == null) {
            throw new BusinessException("测点不存在");
        }
        
        if (!VALID_DATA_TYPES.contains(devicePoint.getDataType())) {
            throw new BusinessException("无效的数据类型: " + devicePoint.getDataType());
        }
        
        return updateById(devicePoint);
    }
    
    @Override
    public boolean deleteDevicePoint(Long id) {
        DevicePoint point = getById(id);
        if (point == null) {
            throw new BusinessException("测点不存在");
        }
        return removeById(id);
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
    
    private static final Set<String> VALID_AGGREGATION_TYPES = Set.of("mean", "sum", "min", "max");
    
    @Override
    public List<PointChartConfigDTO> getChartConfig(Long deviceId) {
        List<DevicePoint> points = listByDeviceId(deviceId);
        return points.stream().map(point -> {
            PointChartConfigDTO dto = new PointChartConfigDTO();
            dto.setId(point.getId());
            dto.setDeviceId(point.getDeviceId());
            dto.setPointIdentifier(point.getPointIdentifier());
            dto.setPointName(point.getPointName());
            dto.setDataType(point.getDataType());
            dto.setPrecision(point.getPrecision());
            dto.setUnit(point.getUnit());
            dto.setAggregationType(point.getAggregationType() != null ? point.getAggregationType() : "mean");
            return dto;
        }).collect(Collectors.toList());
    }
    
    @Override
    public boolean updateAggregationType(Long pointId, String aggregationType) {
        if (!VALID_AGGREGATION_TYPES.contains(aggregationType.toLowerCase())) {
            throw new BusinessException("无效的聚合类型: " + aggregationType + "，有效值为: mean, sum, min, max");
        }
        
        DevicePoint point = getById(pointId);
        if (point == null) {
            throw new BusinessException("测点不存在");
        }
        
        if (!IotConstant.Point.DATA_TYPE_INTEGER.equals(point.getDataType()) && 
            !IotConstant.Point.DATA_TYPE_FLOAT.equals(point.getDataType())) {
            throw new BusinessException("只有数值类型测点支持聚合配置");
        }
        
        point.setAggregationType(aggregationType.toLowerCase());
        return updateById(point);
    }
    
    @Override
    public boolean updateHouseDisplay(Long id, PointDisplayConfigDTO config) {
        DevicePoint point = getById(id);
        if (point == null) {
            throw new BusinessException("测点不存在");
        }
        DevicePoint updatePoint = new DevicePoint();
        updatePoint.setId(id);
        if (config.getShowInHouse() != null) {
            updatePoint.setShowInHouse(config.getShowInHouse());
        }
        if (config.getDisplayOrder() != null) {
            updatePoint.setDisplayOrder(config.getDisplayOrder());
        }
        if (config.getPrecision() != null) {
            updatePoint.setPrecision(config.getPrecision());
        }
        return updateById(updatePoint);
    }
    
    @Override
    public boolean batchUpdateHouseDisplay(List<PointDisplayConfigDTO> configs) {
        for (PointDisplayConfigDTO config : configs) {
            if (config.getPointId() == null) {
                continue;
            }
            DevicePoint updatePoint = new DevicePoint();
            updatePoint.setId(config.getPointId());
            if (config.getShowInHouse() != null) {
                updatePoint.setShowInHouse(config.getShowInHouse());
            }
            if (config.getDisplayOrder() != null) {
                updatePoint.setDisplayOrder(config.getDisplayOrder());
            }
            if (config.getPrecision() != null) {
                updatePoint.setPrecision(config.getPrecision());
            }
            updateById(updatePoint);
        }
        return true;
    }
}

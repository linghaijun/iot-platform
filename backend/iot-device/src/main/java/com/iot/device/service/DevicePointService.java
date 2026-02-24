package com.iot.device.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.iot.device.dto.PointChartConfigDTO;
import com.iot.device.dto.PointDisplayConfigDTO;
import com.iot.device.entity.DevicePoint;

import java.util.List;

public interface DevicePointService extends IService<DevicePoint> {
    
    IPage<DevicePoint> pageDevicePoint(int pageNum, int pageSize, Long deviceId, String pointIdentifier);
    
    List<DevicePoint> listByDeviceId(Long deviceId);
    
    DevicePoint getByDeviceAndPoint(Long deviceId, String pointIdentifier);
    
    boolean createDevicePoint(DevicePoint devicePoint);
    
    boolean updateDevicePoint(DevicePoint devicePoint);
    
    boolean deleteDevicePoint(Long id);
    
    boolean validateDataType(String dataType, Object value);
    
    List<PointChartConfigDTO> getChartConfig(Long deviceId);
    
    boolean updateAggregationType(Long pointId, String aggregationType);
    
    boolean updateHouseDisplay(Long id, PointDisplayConfigDTO config);
    
    boolean batchUpdateHouseDisplay(List<PointDisplayConfigDTO> configs);
}

package com.iot.device.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.iot.device.entity.DeviceTypePoint;

import java.util.List;

public interface DeviceTypePointService {

    List<DeviceTypePoint> listByDeviceTypeId(Long deviceTypeId);

    IPage<DeviceTypePoint> pageDeviceTypePoint(int pageNum, int pageSize, Long deviceTypeId, String pointName);

    DeviceTypePoint getById(Long id);

    boolean createDeviceTypePoint(DeviceTypePoint deviceTypePoint);

    boolean updateDeviceTypePoint(DeviceTypePoint deviceTypePoint);

    boolean deleteDeviceTypePoint(Long id);

    boolean validateDataType(String dataType, Object value);

    boolean hasReadAccess(DeviceTypePoint point);

    boolean hasWriteAccess(DeviceTypePoint point);
}

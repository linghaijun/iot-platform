package com.iot.device.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.iot.device.entity.DevicePoint;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DevicePointMapper extends BaseMapper<DevicePoint> {
}

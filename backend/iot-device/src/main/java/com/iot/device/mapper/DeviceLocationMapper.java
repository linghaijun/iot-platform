package com.iot.device.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.iot.device.entity.DeviceLocation;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DeviceLocationMapper extends BaseMapper<DeviceLocation> {
}

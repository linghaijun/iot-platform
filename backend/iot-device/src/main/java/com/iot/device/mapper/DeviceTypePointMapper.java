package com.iot.device.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.iot.device.entity.DeviceTypePoint;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface DeviceTypePointMapper extends BaseMapper<DeviceTypePoint> {

    @Select("SELECT * FROM device_type_point WHERE device_type_id = #{deviceTypeId} AND deleted = 0 ORDER BY id")
    List<DeviceTypePoint> selectByDeviceTypeId(@Param("deviceTypeId") Long deviceTypeId);

    IPage<DeviceTypePoint> selectPageByDeviceTypeId(Page<DeviceTypePoint> page, 
                                                     @Param("deviceTypeId") Long deviceTypeId,
                                                     @Param("pointName") String pointName);
}

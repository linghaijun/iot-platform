package com.iot.simulator.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.iot.simulator.entity.SimulatorConfigEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SimulatorConfigMapper extends BaseMapper<SimulatorConfigEntity> {
}

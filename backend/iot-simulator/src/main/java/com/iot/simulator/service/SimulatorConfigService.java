package com.iot.simulator.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.iot.simulator.dto.SimulatorConfigRequest;
import com.iot.simulator.entity.SimulatorConfigEntity;
import java.util.List;

public interface SimulatorConfigService extends IService<SimulatorConfigEntity> {
    
    List<SimulatorConfigEntity> listAllConfigs();
    
    SimulatorConfigEntity saveConfig(String name, SimulatorConfigRequest request);
    
    SimulatorConfigEntity loadConfig(Long id);
    
    SimulatorConfigEntity updateConfig(Long configId, SimulatorConfigRequest request);
    
    boolean deleteConfig(Long id);
    
    SimulatorConfigEntity getByName(String name);
}

package com.iot.simulator.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.iot.simulator.dto.SimulatorConfigRequest;
import com.iot.simulator.entity.SimulatorConfigEntity;
import com.iot.simulator.mapper.SimulatorConfigMapper;
import com.iot.simulator.service.SimulatorConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.List;

@Slf4j
@Service
public class SimulatorConfigServiceImpl extends ServiceImpl<SimulatorConfigMapper, SimulatorConfigEntity> implements SimulatorConfigService {
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    @Override
    public List<SimulatorConfigEntity> listAllConfigs() {
        return list(new LambdaQueryWrapper<SimulatorConfigEntity>()
                .orderByDesc(SimulatorConfigEntity::getUpdateTime));
    }

    
    @Override
    public SimulatorConfigEntity saveConfig(String name, SimulatorConfigRequest request) {
        SimulatorConfigEntity entity;
        
        // 如果有configId，则更新现有配置
        if (request.getConfigId() != null) {
            entity = getById(request.getConfigId());
            if (entity == null) {
                entity = new SimulatorConfigEntity();
                entity.setName(name);
                entity.setStatus("IDLE");
            }
        } else {
            entity = new SimulatorConfigEntity();
            entity.setName(name);
            entity.setStatus("IDLE");
        }
        
        entity.setDeviceCount(request.getDeviceCount() != null ? request.getDeviceCount() : 10);
        entity.setDataFrequencyMs(request.getDataFrequencyMs() != null ? request.getDataFrequencyMs() : 1000);
        entity.setDeviceTypeId(request.getDeviceTypeId());
        
        if (request.getPointConfigs() != null && !request.getPointConfigs().isEmpty()) {
            try {
                entity.setPointConfigs(objectMapper.writeValueAsString(request.getPointConfigs()));
            } catch (JsonProcessingException e) {
                log.error("Failed to serialize point configs", e);
            }
        }
        
        if (request.getDeviceIds() != null && !request.getDeviceIds().isEmpty()) {
            try {
                entity.setDeviceIds(objectMapper.writeValueAsString(request.getDeviceIds()));
            } catch (JsonProcessingException e) {
                log.error("Failed to serialize device ids", e);
            }
        }
        
        saveOrUpdate(entity);
        return entity;
    }
    
    @Override
    public SimulatorConfigEntity loadConfig(Long id) {
        return getById(id);
    }
    
    @Override
    public SimulatorConfigEntity updateConfig(Long configId, SimulatorConfigRequest request) {
        SimulatorConfigEntity entity = getById(configId);
        if (entity == null) {
            throw new IllegalArgumentException("Config not found: " + configId);
        }
        
        if (request.getName() != null) {
            entity.setName(request.getName());
        }
        entity.setDeviceCount(request.getDeviceCount() != null ? request.getDeviceCount() : 10);
        entity.setDataFrequencyMs(request.getDataFrequencyMs() != null ? request.getDataFrequencyMs() : 1000);
        entity.setDeviceTypeId(request.getDeviceTypeId());
        
        if (request.getPointConfigs() != null) {
            try {
                entity.setPointConfigs(objectMapper.writeValueAsString(request.getPointConfigs()));
            } catch (JsonProcessingException e) {
                log.error("Failed to serialize point configs", e);
            }
        }
        
        if (request.getDeviceIds() != null) {
            try {
                entity.setDeviceIds(objectMapper.writeValueAsString(request.getDeviceIds()));
            } catch (JsonProcessingException e) {
                log.error("Failed to serialize device ids", e);
            }
        }
        
        updateById(entity);
        return entity;
    }
    
    @Override
    public boolean deleteConfig(Long id) {
        return removeById(id);
    }
    
    @Override
    public SimulatorConfigEntity getByName(String name) {
        return getOne(new LambdaQueryWrapper<SimulatorConfigEntity>()
                .eq(SimulatorConfigEntity::getName, name));
    }
    
    public List<SimulatorConfigRequest.PointConfig> parsePointConfigs(String json) {
        if (json == null || json.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.readValue(json, new TypeReference<List<SimulatorConfigRequest.PointConfig>>() {});
        } catch (JsonProcessingException e) {
            log.error("Failed to parse point configs", e);
            return null;
        }
    }
    
    public List<Long> parseDeviceIds(String json) {
        if (json == null || json.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.readValue(json, new TypeReference<List<Long>>() {});
        } catch (JsonProcessingException e) {
            log.error("Failed to parse device ids", e);
            return null;
        }
    }
}

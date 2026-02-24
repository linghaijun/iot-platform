package com.iot.simulator.service;

import com.iot.simulator.entity.SimulatorInstance;
import com.iot.simulator.entity.SimulatedDevice;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
public class SimulatorInstanceManager {
    
    // 存储所有模拟器实例，key 为 configId
    private final Map<Long, SimulatorInstance> instances = new ConcurrentHashMap<>();
    
    // 创建或获取实例
    public SimulatorInstance getOrCreateInstance(Long configId, String name) {
        return instances.computeIfAbsent(configId, id -> {
            SimulatorInstance instance = new SimulatorInstance(id, name);
            log.info("Created new simulator instance for configId: {}", id);
            return instance;
        });
    }
    
    // 获取实例
    public Optional<SimulatorInstance> getInstance(Long configId) {
        return Optional.ofNullable(instances.get(configId));
    }
    
    // 获取所有实例
    public List<SimulatorInstance> getAllInstances() {
        return List.copyOf(instances.values());
    }
    
    // 检查实例是否存在
    public boolean hasInstance(Long configId) {
        return instances.containsKey(configId);
    }
    
    // 移除实例
    public SimulatorInstance removeInstance(Long configId) {
        SimulatorInstance instance = instances.remove(configId);
        if (instance != null) {
            instance.cleanup();
            log.info("Removed simulator instance for configId: {}", configId);
        }
        return instance;
    }
    
    // 获取实例中的设备
    public Optional<SimulatedDevice> getDevice(Long configId, String deviceId) {
        return getInstance(configId)
                .map(instance -> instance.getDevice(deviceId));
    }
    
    // 获取所有运行中的实例
    public List<SimulatorInstance> getRunningInstances() {
        return instances.values().stream()
                .filter(SimulatorInstance::isRunning)
                .toList();
    }
    
    // 停止所有实例
    public void stopAll() {
        instances.values().forEach(SimulatorInstance::stop);
        log.info("All simulator instances stopped");
    }
    
    // 清理所有实例
    public void cleanup() {
        instances.values().forEach(SimulatorInstance::cleanup);
        instances.clear();
        log.info("All simulator instances cleaned up");
    }
}

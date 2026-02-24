package com.iot.simulator.service;

import com.iot.simulator.client.DeviceServiceClient;
import com.iot.simulator.dto.RealDeviceDTO;
import com.iot.simulator.dto.SimulatorConfigRequest;
import com.iot.simulator.dto.SimulatorStatusResponse;
import com.iot.simulator.entity.SimulatorConfigEntity;
import com.iot.simulator.entity.SimulatorInstance;
import com.iot.simulator.entity.SimulatedDevice;
import com.iot.simulator.entity.SimulatedPoint;
import com.iot.simulator.generator.ValueGenerator;
import com.iot.simulator.service.impl.SimulatorConfigServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class SimulatorControlService {
    
    @Autowired
    private SimulatorInstanceManager instanceManager;
    
    @Autowired
    private MqttDataPublisher mqttDataPublisher;
    
    @Autowired
    private ValueGenerator valueGenerator;
    
    @Autowired
    private SimulatorConfigServiceImpl configService;
    
    @Autowired
    private DeviceServiceClient deviceServiceClient;
    
    // 每个实例的数值生成器
    private final Map<Long, ValueGenerator> valueGenerators = new ConcurrentHashMap<>();
    
    // 配置模拟器实例
    public SimulatorInstance configure(Long configId, SimulatorConfigRequest request) {
        String name = request.getName() != null ? request.getName() : "Simulator-" + configId;
        SimulatorInstance instance = instanceManager.getOrCreateInstance(configId, name);
        
        instance.setName(name);
        instance.setDeviceCount(request.getDeviceCount() != null ? request.getDeviceCount() : 10);
        instance.setDataFrequencyMs(request.getDataFrequencyMs() != null ? request.getDataFrequencyMs() : 1000);
        instance.setDeviceTypeId(request.getDeviceTypeId());
        instance.setPointConfigs(request.getPointConfigs());
        instance.setDeviceIds(request.getDeviceIds());
        
        // 初始化设备
        List<SimulatedDevice> devices = createDevices(
            instance.getDeviceCount(),
            request.getDeviceTypeId(),
            request.getPointConfigs(),
            request.getDeviceIds()
        );
        instance.initializeDevices(devices);
        
        // 初始化数值生成器
        ValueGenerator generator = new ValueGenerator();
        generator.resetAllPhases();
        valueGenerators.put(configId, generator);
        
        log.info("Simulator instance {} configured: {} devices, {}ms frequency", 
            configId, instance.getDeviceCount(), instance.getDataFrequencyMs());
        
        return instance;
    }
    
    // 从数据库加载配置
    public SimulatorInstance loadConfig(Long configId) {
        SimulatorConfigEntity entity = configService.loadConfig(configId);
        if (entity == null) {
            throw new IllegalArgumentException("Config not found: " + configId);
        }
        
        SimulatorConfigRequest request = new SimulatorConfigRequest();
        request.setName(entity.getName());
        request.setDeviceCount(entity.getDeviceCount());
        request.setDataFrequencyMs(entity.getDataFrequencyMs());
        request.setDeviceTypeId(entity.getDeviceTypeId());
        request.setPointConfigs(configService.parsePointConfigs(entity.getPointConfigs()));
        request.setDeviceIds(configService.parseDeviceIds(entity.getDeviceIds()));
        
        SimulatorInstance instance = configure(configId, request);
        instance.setConfigId(configId);
        
        return instance;
    }
    
    // 保存配置
    public Long saveConfig(String name, SimulatorConfigRequest request) {
        SimulatorConfigEntity entity = configService.saveConfig(name, request);
        return entity.getId();
    }
    
    // 更新配置
    public Long updateConfig(Long configId, SimulatorConfigRequest request) {
        SimulatorConfigEntity entity = configService.updateConfig(configId, request);
        
        // 如果实例存在且未在运行，重新加载配置以更新设备列表
        instanceManager.getInstance(configId).ifPresent(instance -> {
            if (!instance.isRunning()) {
                log.info("Reloading config {} after update, instance is not running", configId);
                loadConfig(configId);
            } else {
                log.info("Config {} updated but instance is running, changes will apply on next start", configId);
            }
        });
        
        return entity.getId();
    }
    
    // 获取所有配置
    public List<SimulatorConfigEntity> listConfigs() {
        return configService.listAllConfigs();
    }
    
    // 删除配置
    public boolean deleteConfig(Long configId) {
        // 先停止并移除实例
        instanceManager.removeInstance(configId);
        valueGenerators.remove(configId);
        return configService.deleteConfig(configId);
    }
    
    // 启动模拟器
    public synchronized void start(Long configId) {
        // 总是重新加载配置，确保使用最新的设备列表
        loadConfig(configId);
        
        SimulatorInstance instance = instanceManager.getInstance(configId)
            .orElseThrow(() -> new IllegalStateException("Simulator instance not found: " + configId));
        
        if (instance.isRunning()) {
            log.warn("Simulator instance {} is already running", configId);
            return;
        }
        
        ValueGenerator generator = valueGenerators.get(configId);
        if (generator == null) {
            generator = new ValueGenerator();
            valueGenerators.put(configId, generator);
        }
        
        final ValueGenerator finalGenerator = generator;
        
        instance.start(
            () -> publishTelemetryForInstance(instance, finalGenerator),
            () -> publishHeartbeatForInstance(instance)
        );
    }
    
    // 停止模拟器
    public synchronized void stop(Long configId) {
        SimulatorInstance instance = instanceManager.getInstance(configId)
            .orElseThrow(() -> new IllegalStateException("Simulator instance not found: " + configId));
        
        instance.stop();
    }
    
    // 暂停模拟器
    public synchronized void pause(Long configId) {
        SimulatorInstance instance = instanceManager.getInstance(configId)
            .orElseThrow(() -> new IllegalStateException("Simulator instance not found: " + configId));
        
        instance.pause();
    }
    
    // 恢复模拟器
    public synchronized void resume(Long configId) {
        SimulatorInstance instance = instanceManager.getInstance(configId)
            .orElseThrow(() -> new IllegalStateException("Simulator instance not found: " + configId));
        
        ValueGenerator generator = valueGenerators.get(configId);
        if (generator == null) {
            generator = new ValueGenerator();
            valueGenerators.put(configId, generator);
        }
        
        final ValueGenerator finalGenerator = generator;
        
        instance.resume(
            () -> publishTelemetryForInstance(instance, finalGenerator),
            () -> publishHeartbeatForInstance(instance)
        );
    }
    
    // 获取单个实例状态
    public SimulatorStatusResponse getStatus(Long configId) {
        return instanceManager.getInstance(configId)
            .map(this::buildStatusResponse)
            .orElseGet(() -> {
                SimulatorStatusResponse response = new SimulatorStatusResponse();
                response.setConfigId(configId);
                response.setStatus(SimulatorInstance.SimulatorStatus.IDLE);
                response.setDeviceCount(0);
                response.setDataFrequencyMs(1000);
                response.setActiveDeviceCount(0);
                response.setTotalDataPointsGenerated(0L);
                return response;
            });
    }
    
    // 获取所有实例状态
    public List<SimulatorStatusResponse> getAllStatus() {
        List<SimulatorStatusResponse> responses = new ArrayList<>();
        
        // 获取所有已保存的配置
        List<SimulatorConfigEntity> configs = configService.listAllConfigs();
        
        for (SimulatorConfigEntity config : configs) {
            SimulatorStatusResponse response = getStatus(config.getId());
            response.setName(config.getName());
            responses.add(response);
        }
        
        return responses;
    }
    
    // 触发设备离线
    public void triggerDeviceOffline(Long configId, String deviceId) {
        SimulatorInstance instance = instanceManager.getInstance(configId)
            .orElseThrow(() -> new IllegalStateException("Simulator instance not found: " + configId));
        
        SimulatedDevice device = instance.getDevice(deviceId);
        if (device == null) {
            throw new IllegalArgumentException("Device not found: " + deviceId);
        }
        
        device.setStatus(SimulatedDevice.DeviceStatus.OFFLINE);
        mqttDataPublisher.publishOfflineEvent(device);
        log.info("Device {} triggered offline in instance {}", deviceId, configId);
    }
    
    // 触发设备上线
    public void triggerDeviceOnline(Long configId, String deviceId) {
        SimulatorInstance instance = instanceManager.getInstance(configId)
            .orElseThrow(() -> new IllegalStateException("Simulator instance not found: " + configId));
        
        SimulatedDevice device = instance.getDevice(deviceId);
        if (device == null) {
            throw new IllegalArgumentException("Device not found: " + deviceId);
        }
        
        device.setStatus(SimulatedDevice.DeviceStatus.ONLINE);
        log.info("Device {} triggered online in instance {}", deviceId, configId);
    }
    
    // 触发告警
    public void triggerAlert(Long configId, String deviceId, String alertType, String message) {
        SimulatorInstance instance = instanceManager.getInstance(configId)
            .orElseThrow(() -> new IllegalStateException("Simulator instance not found: " + configId));
        
        SimulatedDevice device = instance.getDevice(deviceId);
        if (device == null) {
            throw new IllegalArgumentException("Device not found: " + deviceId);
        }
        
        device.setStatus(SimulatedDevice.DeviceStatus.ALERT);
        mqttDataPublisher.publishAlertEvent(device, alertType, message);
        log.info("Alert triggered for device {} in instance {}: {}", deviceId, configId, alertType);
    }
    
    // 创建设备列表
    private List<SimulatedDevice> createDevices(int deviceCount, Long deviceTypeId, 
            List<SimulatorConfigRequest.PointConfig> pointConfigs, List<Long> realDeviceIds) {
        
        List<SimulatedDevice> devices = new ArrayList<>();
        List<RealDeviceDTO> realDevices = null;
        
        if (realDeviceIds != null && !realDeviceIds.isEmpty()) {
            realDevices = deviceServiceClient.getDevicesByIds(realDeviceIds);
        }
        
        int actualCount = (realDevices != null && !realDevices.isEmpty()) 
                ? realDevices.size() 
                : deviceCount;
        
        for (int i = 0; i < actualCount; i++) {
            SimulatedDevice device;
            if (realDevices != null && i < realDevices.size()) {
                device = createSimulatedDeviceFromReal(realDevices.get(i), deviceTypeId, pointConfigs);
            } else {
                device = createSimulatedDevice(i, deviceTypeId, pointConfigs);
            }
            devices.add(device);
        }
        
        return devices;
    }
    
    // 从真实设备创建模拟设备
    private SimulatedDevice createSimulatedDeviceFromReal(RealDeviceDTO realDevice, Long deviceTypeId, 
            List<SimulatorConfigRequest.PointConfig> pointConfigs) {
        SimulatedDevice device = new SimulatedDevice();
        String deviceId = String.valueOf(realDevice.getId());
        
        device.setDeviceId(deviceId);
        device.setDeviceCode(realDevice.getDeviceCode() != null ? realDevice.getDeviceCode() : "SIM-DEV-" + realDevice.getId());
        device.setDeviceName(realDevice.getDeviceName());
        device.setDeviceTypeId(realDevice.getDeviceTypeId() != null ? realDevice.getDeviceTypeId() : deviceTypeId);
        device.setDeviceTypeName("Real Device");
        device.setStatus(SimulatedDevice.DeviceStatus.ONLINE);
        device.setRealDeviceId(realDevice.getId());
        
        if (pointConfigs != null) {
            for (SimulatorConfigRequest.PointConfig config : pointConfigs) {
                SimulatedPoint point = createSimulatedPoint(config);
                device.getPoints().add(point);
            }
        }
        
        return device;
    }
    
    // 创建模拟设备
    private SimulatedDevice createSimulatedDevice(int index, Long deviceTypeId, 
            List<SimulatorConfigRequest.PointConfig> pointConfigs) {
        SimulatedDevice device = new SimulatedDevice();
        String deviceId = "SIM-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        
        device.setDeviceId(deviceId);
        device.setDeviceCode("SIM-DEV-" + String.format("%04d", index + 1));
        device.setDeviceName("Simulated Device " + (index + 1));
        device.setDeviceTypeId(deviceTypeId);
        device.setDeviceTypeName("Simulator");
        device.setStatus(SimulatedDevice.DeviceStatus.ONLINE);
        
        if (pointConfigs != null) {
            for (SimulatorConfigRequest.PointConfig config : pointConfigs) {
                SimulatedPoint point = createSimulatedPoint(config);
                device.getPoints().add(point);
            }
        }
        
        return device;
    }
    
    // 创建模拟点位
    private SimulatedPoint createSimulatedPoint(SimulatorConfigRequest.PointConfig config) {
        SimulatedPoint point = new SimulatedPoint();
        point.setPointId(config.getPointId() != null ? config.getPointId() : UUID.randomUUID().toString());
        point.setPointName(config.getPointName());
        point.setDataType(config.getDataType() != null ? config.getDataType() : "float");
        point.setUnit(config.getUnit());
        point.setMinValue(config.getMinValue());
        point.setMaxValue(config.getMaxValue());
        point.setConstantValue(config.getConstantValue());
        point.setWaveFrequency(config.getWaveFrequency());
        point.setWaveAmplitude(config.getWaveAmplitude());
        point.setWaveOffset(config.getWaveOffset());
        point.setLinearStep(config.getLinearStep());
        
        if (config.getPattern() != null) {
            try {
                point.setPattern(SimulatedPoint.ValuePattern.valueOf(config.getPattern().toUpperCase()));
            } catch (IllegalArgumentException e) {
                point.setPattern(SimulatedPoint.ValuePattern.RANDOM);
            }
        } else {
            point.setPattern(SimulatedPoint.ValuePattern.RANDOM);
        }
        
        return point;
    }
    
    // 发布遥测数据
    private void publishTelemetryForInstance(SimulatorInstance instance, ValueGenerator generator) {
        try {
            List<SimulatedDevice> devices = instance.getAllDevices();
            for (SimulatedDevice device : devices) {
                mqttDataPublisher.publishTelemetry(device, generator);
            }
            instance.updateLastDataTime();
            instance.incrementDataPoints(devices.size());
        } catch (Exception e) {
            log.error("Error publishing telemetry for instance {}", instance.getConfigId(), e);
        }
    }
    
    // 发布心跳
    private void publishHeartbeatForInstance(SimulatorInstance instance) {
        try {
            List<SimulatedDevice> devices = instance.getAllDevices();
            for (SimulatedDevice device : devices) {
                mqttDataPublisher.publishHeartbeat(device);
            }
        } catch (Exception e) {
            log.error("Error publishing heartbeat for instance {}", instance.getConfigId(), e);
        }
    }
    
    // 构建状态响应
    private SimulatorStatusResponse buildStatusResponse(SimulatorInstance instance) {
        SimulatorStatusResponse response = new SimulatorStatusResponse();
        response.setId(instance.getInstanceId());
        response.setName(instance.getName());
        response.setStatus(instance.getStatus());
        response.setDeviceCount(instance.getDeviceCount());
        response.setDataFrequencyMs(instance.getDataFrequencyMs());
        response.setActiveDeviceCount(instance.getActiveDeviceCount());
        response.setTotalDataPointsGenerated(instance.getTotalDataPointsGenerated());
        response.setStartTime(instance.getStartTime());
        response.setLastDataTime(instance.getLastDataTime());
        response.setDevices(instance.getAllDevices());
        response.setConfigId(instance.getConfigId());
        response.setDeviceTypeId(instance.getDeviceTypeId());
        response.setPointConfigs(instance.getPointConfigs());
        response.setDeviceIds(instance.getDeviceIds());
        return response;
    }
}

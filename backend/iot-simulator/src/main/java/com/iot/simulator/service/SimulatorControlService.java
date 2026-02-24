package com.iot.simulator.service;

import com.iot.simulator.dto.SimulatorConfigRequest;
import com.iot.simulator.dto.SimulatorStatusResponse;
import com.iot.simulator.entity.SimulatorConfig;
import com.iot.simulator.entity.SimulatorConfigEntity;
import com.iot.simulator.entity.SimulatedDevice;
import com.iot.simulator.generator.ValueGenerator;
import com.iot.simulator.service.impl.SimulatorConfigServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
@Service
public class SimulatorControlService {
    
    @Autowired
    private DeviceManagerService deviceManagerService;
    
    @Autowired
    private MqttDataPublisher mqttDataPublisher;
    
    @Autowired
    private ValueGenerator valueGenerator;
    
    @Autowired
    private SimulatorConfigServiceImpl configService;
    
    private final AtomicReference<SimulatorConfig> configRef = new AtomicReference<>();
    
    private Long currentConfigId = null;
    
    private ScheduledExecutorService scheduler;
    
    private ScheduledFuture<?> telemetryTask;
    
    private ScheduledFuture<?> heartbeatTask;
    
    private LocalDateTime startTime;
    
    private LocalDateTime lastDataTime;
    
    public SimulatorConfig configure(SimulatorConfigRequest request) {
        if (isRunning()) {
            throw new IllegalStateException("Cannot configure while simulator is running");
        }
        
        SimulatorConfig config = new SimulatorConfig();
        config.setId(UUID.randomUUID().toString());
        config.setName(request.getName() != null ? request.getName() : "Default Simulator");
        config.setDeviceCount(request.getDeviceCount() != null ? request.getDeviceCount() : 10);
        config.setDataFrequencyMs(request.getDataFrequencyMs() != null ? request.getDataFrequencyMs() : 1000);
        config.setStatus(SimulatorConfig.SimulatorStatus.IDLE);
        config.setCreateTime(LocalDateTime.now());
        
        configRef.set(config);
        
        deviceManagerService.initializeDevicesWithRealNames(
            config.getDeviceCount(),
            request.getDeviceTypeId(),
            request.getPointConfigs(),
            request.getDeviceIds()
        );
        
        valueGenerator.resetAllPhases();
        mqttDataPublisher.resetCounter();
        
        log.info("Simulator configured: {} devices, {}ms frequency", 
            config.getDeviceCount(), config.getDataFrequencyMs());
        
        return config;
    }
    
    public SimulatorConfig loadConfig(Long configId) {
        if (isRunning()) {
            throw new IllegalStateException("Cannot load config while simulator is running");
        }
        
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
        
        currentConfigId = configId;
        
        SimulatorConfig config = configure(request);
        config.setDeviceTypeId(entity.getDeviceTypeId());
        config.setPointConfigs(request.getPointConfigs());
        config.setDeviceIds(request.getDeviceIds());
        
        return config;
    }
    
    public Long saveConfig(String name, SimulatorConfigRequest request) {
        SimulatorConfigEntity entity = configService.saveConfig(name, request);
        currentConfigId = entity.getId();
        return entity.getId();
    }
    
    public List<SimulatorConfigEntity> listConfigs() {
        return configService.listAllConfigs();
    }
    
    public boolean deleteConfig(Long configId) {
        if (configId.equals(currentConfigId)) {
            currentConfigId = null;
        }
        return configService.deleteConfig(configId);
    }
    
    public synchronized void start() {
        SimulatorConfig config = configRef.get();
        if (config == null) {
            throw new IllegalStateException("Simulator not configured");
        }
        
        if (isRunning()) {
            log.warn("Simulator is already running");
            return;
        }
        
        scheduler = Executors.newScheduledThreadPool(2);
        
        int frequencyMs = config.getDataFrequencyMs();
        
        telemetryTask = scheduler.scheduleAtFixedRate(
            this::publishTelemetryForAllDevices,
            0,
            frequencyMs,
            TimeUnit.MILLISECONDS
        );
        
        heartbeatTask = scheduler.scheduleAtFixedRate(
            this::publishHeartbeatForAllDevices,
            0,
            Math.max(frequencyMs * 10, 10000),
            TimeUnit.MILLISECONDS
        );
        
        config.setStatus(SimulatorConfig.SimulatorStatus.RUNNING);
        startTime = LocalDateTime.now();
        lastDataTime = startTime;
        
        log.info("Simulator started with {} devices", config.getDeviceCount());
    }
    
    public synchronized void stop() {
        if (!isRunning()) {
            log.warn("Simulator is not running");
            return;
        }
        
        if (telemetryTask != null) {
            telemetryTask.cancel(false);
            telemetryTask = null;
        }
        
        if (heartbeatTask != null) {
            heartbeatTask.cancel(false);
            heartbeatTask = null;
        }
        
        if (scheduler != null) {
            scheduler.shutdown();
            try {
                if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                    scheduler.shutdownNow();
                }
            } catch (InterruptedException e) {
                scheduler.shutdownNow();
                Thread.currentThread().interrupt();
            }
            scheduler = null;
        }
        
        SimulatorConfig config = configRef.get();
        if (config != null) {
            config.setStatus(SimulatorConfig.SimulatorStatus.STOPPED);
        }
        
        log.info("Simulator stopped");
    }
    
    public synchronized void pause() {
        SimulatorConfig config = configRef.get();
        if (config == null || config.getStatus() != SimulatorConfig.SimulatorStatus.RUNNING) {
            throw new IllegalStateException("Simulator is not running");
        }
        
        if (telemetryTask != null) {
            telemetryTask.cancel(false);
            telemetryTask = null;
        }
        
        if (heartbeatTask != null) {
            heartbeatTask.cancel(false);
            heartbeatTask = null;
        }
        
        if (scheduler != null) {
            scheduler.shutdown();
            scheduler = null;
        }
        
        config.setStatus(SimulatorConfig.SimulatorStatus.PAUSED);
        log.info("Simulator paused");
    }
    
    public synchronized void resume() {
        SimulatorConfig config = configRef.get();
        if (config == null || config.getStatus() != SimulatorConfig.SimulatorStatus.PAUSED) {
            throw new IllegalStateException("Simulator is not paused");
        }
        
        scheduler = Executors.newScheduledThreadPool(2);
        
        int frequencyMs = config.getDataFrequencyMs();
        
        telemetryTask = scheduler.scheduleAtFixedRate(
            this::publishTelemetryForAllDevices,
            0,
            frequencyMs,
            TimeUnit.MILLISECONDS
        );
        
        heartbeatTask = scheduler.scheduleAtFixedRate(
            this::publishHeartbeatForAllDevices,
            0,
            Math.max(frequencyMs * 10, 10000),
            TimeUnit.MILLISECONDS
        );
        
        config.setStatus(SimulatorConfig.SimulatorStatus.RUNNING);
        log.info("Simulator resumed");
    }
    
    public void triggerDeviceOffline(String deviceId) {
        SimulatedDevice device = deviceManagerService.getDevice(deviceId)
            .orElseThrow(() -> new IllegalArgumentException("Device not found: " + deviceId));
        
        deviceManagerService.setDeviceOffline(deviceId, true);
        mqttDataPublisher.publishOfflineEvent(device);
        
        log.info("Device {} triggered offline", deviceId);
    }
    
    public void triggerDeviceOnline(String deviceId) {
        deviceManagerService.setDeviceOnline(deviceId, true);
        log.info("Device {} triggered online", deviceId);
    }
    
    public void triggerAlert(String deviceId, String alertType, String message) {
        SimulatedDevice device = deviceManagerService.getDevice(deviceId)
            .orElseThrow(() -> new IllegalArgumentException("Device not found: " + deviceId));
        
        deviceManagerService.setDeviceAlert(deviceId, true);
        mqttDataPublisher.publishAlertEvent(device, alertType, message);
        
        log.info("Alert triggered for device {}: {}", deviceId, alertType);
    }
    
    public SimulatorStatusResponse getStatus() {
        SimulatorConfig config = configRef.get();
        SimulatorStatusResponse response = new SimulatorStatusResponse();
        
        if (config == null) {
            response.setStatus(SimulatorConfig.SimulatorStatus.IDLE);
            response.setDeviceCount(0);
            response.setDataFrequencyMs(1000);
            response.setActiveDeviceCount(0);
            response.setTotalDataPointsGenerated(0L);
            return response;
        }
        
        response.setId(config.getId());
        response.setName(config.getName());
        response.setStatus(config.getStatus());
        response.setDeviceCount(config.getDeviceCount());
        response.setDataFrequencyMs(config.getDataFrequencyMs());
        response.setActiveDeviceCount(deviceManagerService.getActiveDeviceCount());
        response.setTotalDataPointsGenerated(mqttDataPublisher.getTotalDataPointsGenerated());
        response.setStartTime(startTime);
        response.setLastDataTime(lastDataTime);
        response.setDevices(deviceManagerService.getAllDevices());
        response.setConfigId(currentConfigId);
        response.setDeviceTypeId(config.getDeviceTypeId());
        response.setPointConfigs(config.getPointConfigs());
        response.setDeviceIds(config.getDeviceIds());
        
        return response;
    }
    
    public boolean isRunning() {
        SimulatorConfig config = configRef.get();
        return config != null && config.getStatus() == SimulatorConfig.SimulatorStatus.RUNNING;
    }
    
    private void publishTelemetryForAllDevices() {
        try {
            List<SimulatedDevice> devices = deviceManagerService.getAllDevices();
            for (SimulatedDevice device : devices) {
                mqttDataPublisher.publishTelemetry(device);
            }
            lastDataTime = LocalDateTime.now();
        } catch (Exception e) {
            log.error("Error publishing telemetry", e);
        }
    }
    
    private void publishHeartbeatForAllDevices() {
        try {
            List<SimulatedDevice> devices = deviceManagerService.getAllDevices();
            for (SimulatedDevice device : devices) {
                mqttDataPublisher.publishHeartbeat(device);
            }
        } catch (Exception e) {
            log.error("Error publishing heartbeat", e);
        }
    }
}

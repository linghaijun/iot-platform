package com.iot.simulator.entity;

import com.iot.simulator.dto.SimulatorConfigRequest;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

@Data
@Slf4j
public class SimulatorInstance {
    
    private Long configId;
    private String instanceId;
    private String name;
    private Integer deviceCount;
    private Integer dataFrequencyMs;
    private SimulatorStatus status;
    private Long deviceTypeId;
    private List<SimulatorConfigRequest.PointConfig> pointConfigs;
    private List<Long> deviceIds;
    
    private LocalDateTime createTime;
    private LocalDateTime startTime;
    private LocalDateTime lastDataTime;
    private Long totalDataPointsGenerated;
    
    // 设备管理
    private Map<String, SimulatedDevice> devices = new ConcurrentHashMap<>();
    
    // 调度器
    private ScheduledExecutorService scheduler;
    private ScheduledFuture<?> telemetryTask;
    private ScheduledFuture<?> heartbeatTask;
    
    public enum SimulatorStatus {
        IDLE, RUNNING, PAUSED, STOPPED
    }
    
    public SimulatorInstance() {
        this.instanceId = UUID.randomUUID().toString();
        this.status = SimulatorStatus.IDLE;
        this.createTime = LocalDateTime.now();
        this.totalDataPointsGenerated = 0L;
    }
    
    public SimulatorInstance(Long configId, String name) {
        this();
        this.configId = configId;
        this.name = name;
    }
    
    // 初始化设备
    public void initializeDevices(List<SimulatedDevice> deviceList) {
        devices.clear();
        for (SimulatedDevice device : deviceList) {
            devices.put(device.getDeviceId(), device);
        }
        this.deviceCount = deviceList.size();
    }
    
    // 获取所有设备
    public List<SimulatedDevice> getAllDevices() {
        return List.copyOf(devices.values());
    }
    
    // 获取单个设备
    public SimulatedDevice getDevice(String deviceId) {
        return devices.get(deviceId);
    }
    
    // 获取在线设备数量
    public int getActiveDeviceCount() {
        return (int) devices.values().stream()
                .filter(d -> d.getStatus() == SimulatedDevice.DeviceStatus.ONLINE)
                .count();
    }
    
    // 启动模拟器
    public synchronized void start(Runnable telemetryTask, Runnable heartbeatTask) {
        if (status == SimulatorStatus.RUNNING) {
            log.warn("Simulator instance {} is already running", configId);
            return;
        }
        
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdown();
        }
        
        scheduler = Executors.newScheduledThreadPool(2);
        int frequencyMs = dataFrequencyMs != null ? dataFrequencyMs : 1000;
        
        this.telemetryTask = scheduler.scheduleAtFixedRate(
            telemetryTask, 0, frequencyMs, TimeUnit.MILLISECONDS
        );
        
        this.heartbeatTask = scheduler.scheduleAtFixedRate(
            heartbeatTask, 0, Math.max(frequencyMs * 10, 10000), TimeUnit.MILLISECONDS
        );
        
        status = SimulatorStatus.RUNNING;
        startTime = LocalDateTime.now();
        lastDataTime = startTime;
        
        log.info("Simulator instance {} started with {} devices", configId, deviceCount);
    }
    
    // 停止模拟器
    public synchronized void stop() {
        if (status != SimulatorStatus.RUNNING && status != SimulatorStatus.PAUSED) {
            log.warn("Simulator instance {} is not running", configId);
            return;
        }
        
        cancelTasks();
        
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
        
        status = SimulatorStatus.STOPPED;
        log.info("Simulator instance {} stopped", configId);
    }
    
    // 暂停模拟器
    public synchronized void pause() {
        if (status != SimulatorStatus.RUNNING) {
            throw new IllegalStateException("Simulator is not running");
        }
        
        cancelTasks();
        status = SimulatorStatus.PAUSED;
        log.info("Simulator instance {} paused", configId);
    }
    
    // 恢复模拟器
    public synchronized void resume(Runnable telemetryTask, Runnable heartbeatTask) {
        if (status != SimulatorStatus.PAUSED) {
            throw new IllegalStateException("Simulator is not paused");
        }
        
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdown();
        }
        
        scheduler = Executors.newScheduledThreadPool(2);
        int frequencyMs = dataFrequencyMs != null ? dataFrequencyMs : 1000;
        
        this.telemetryTask = scheduler.scheduleAtFixedRate(
            telemetryTask, 0, frequencyMs, TimeUnit.MILLISECONDS
        );
        
        this.heartbeatTask = scheduler.scheduleAtFixedRate(
            heartbeatTask, 0, Math.max(frequencyMs * 10, 10000), TimeUnit.MILLISECONDS
        );
        
        status = SimulatorStatus.RUNNING;
        log.info("Simulator instance {} resumed", configId);
    }
    
    // 取消定时任务
    private void cancelTasks() {
        if (telemetryTask != null) {
            telemetryTask.cancel(false);
            telemetryTask = null;
        }
        
        if (heartbeatTask != null) {
            heartbeatTask.cancel(false);
            heartbeatTask = null;
        }
    }
    
    // 更新最后数据时间
    public void updateLastDataTime() {
        this.lastDataTime = LocalDateTime.now();
    }
    
    // 增加数据点计数
    public void incrementDataPoints(long count) {
        this.totalDataPointsGenerated += count;
    }
    
    // 是否正在运行
    public boolean isRunning() {
        return status == SimulatorStatus.RUNNING;
    }
    
    // 是否已暂停
    public boolean isPaused() {
        return status == SimulatorStatus.PAUSED;
    }
    
    // 清理资源
    public void cleanup() {
        stop();
        devices.clear();
    }
}

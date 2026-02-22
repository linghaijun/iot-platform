package com.iot.simulator.service;

import com.iot.simulator.client.DeviceServiceClient;
import com.iot.simulator.dto.RealDeviceDTO;
import com.iot.simulator.dto.SimulatorConfigRequest;
import com.iot.simulator.entity.SimulatedDevice;
import com.iot.simulator.entity.SimulatedPoint;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class DeviceManagerServiceImpl implements DeviceManagerService {
    
    private final Map<String, SimulatedDevice> devices = new ConcurrentHashMap<>();
    
    private int deviceCounter = 0;
    
    @Autowired
    private DeviceServiceClient deviceServiceClient;
    
    @Override
    public void initializeDevices(int deviceCount, Long deviceTypeId, List<SimulatorConfigRequest.PointConfig> pointConfigs) {
        initializeDevicesWithRealNames(deviceCount, deviceTypeId, pointConfigs, null);
    }
    
    @Override
    public void initializeDevicesWithRealNames(int deviceCount, Long deviceTypeId, List<SimulatorConfigRequest.PointConfig> pointConfigs, List<Long> realDeviceIds) {
        clearAllDevices();
        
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
            devices.put(device.getDeviceId(), device);
        }
        
        deviceCounter = actualCount;
    }
    
    private SimulatedDevice createSimulatedDeviceFromReal(RealDeviceDTO realDevice, Long deviceTypeId, List<SimulatorConfigRequest.PointConfig> pointConfigs) {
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
        } else {
            device.getPoints().addAll(createDefaultPoints());
        }
        
        return device;
    }
    
    private SimulatedDevice createSimulatedDevice(int index, Long deviceTypeId, List<SimulatorConfigRequest.PointConfig> pointConfigs) {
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
        } else {
            device.getPoints().addAll(createDefaultPoints());
        }
        
        return device;
    }
    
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
    
    private List<SimulatedPoint> createDefaultPoints() {
        List<SimulatedPoint> points = new ArrayList<>();
        
        SimulatedPoint temperature = new SimulatedPoint();
        temperature.setPointId("temperature");
        temperature.setPointName("Temperature");
        temperature.setDataType("float");
        temperature.setUnit("°C");
        temperature.setPattern(SimulatedPoint.ValuePattern.SINE_WAVE);
        temperature.setMinValue(15);
        temperature.setMaxValue(35);
        temperature.setWaveAmplitude(10.0);
        temperature.setWaveOffset(25.0);
        temperature.setWaveFrequency(0.5);
        points.add(temperature);
        
        SimulatedPoint humidity = new SimulatedPoint();
        humidity.setPointId("humidity");
        humidity.setPointName("Humidity");
        humidity.setDataType("float");
        humidity.setUnit("%");
        humidity.setPattern(SimulatedPoint.ValuePattern.RANDOM);
        humidity.setMinValue(30);
        humidity.setMaxValue(80);
        points.add(humidity);
        
        SimulatedPoint pressure = new SimulatedPoint();
        pressure.setPointId("pressure");
        pressure.setPointName("Pressure");
        pressure.setDataType("float");
        pressure.setUnit("kPa");
        pressure.setPattern(SimulatedPoint.ValuePattern.LINEAR);
        pressure.setMinValue(95);
        pressure.setMaxValue(105);
        pressure.setLinearStep(0.5);
        points.add(pressure);
        
        return points;
    }
    
    @Override
    public List<SimulatedDevice> getAllDevices() {
        return new ArrayList<>(devices.values());
    }
    
    @Override
    public Optional<SimulatedDevice> getDevice(String deviceId) {
        return Optional.ofNullable(devices.get(deviceId));
    }
    
    @Override
    public void setDeviceOnline(String deviceId, boolean online) {
        SimulatedDevice device = devices.get(deviceId);
        if (device != null) {
            device.setStatus(online ? SimulatedDevice.DeviceStatus.ONLINE : SimulatedDevice.DeviceStatus.OFFLINE);
        }
    }
    
    @Override
    public void setDeviceOffline(String deviceId, boolean offline) {
        SimulatedDevice device = devices.get(deviceId);
        if (device != null) {
            device.setStatus(offline ? SimulatedDevice.DeviceStatus.OFFLINE : SimulatedDevice.DeviceStatus.ONLINE);
        }
    }
    
    @Override
    public void setDeviceAlert(String deviceId, boolean alert) {
        SimulatedDevice device = devices.get(deviceId);
        if (device != null) {
            device.setStatus(alert ? SimulatedDevice.DeviceStatus.ALERT : SimulatedDevice.DeviceStatus.ONLINE);
        }
    }
    
    @Override
    public void updateDeviceStatus(String deviceId, SimulatedDevice.DeviceStatus status) {
        SimulatedDevice device = devices.get(deviceId);
        if (device != null) {
            device.setStatus(status);
        }
    }
    
    @Override
    public void clearAllDevices() {
        devices.clear();
        deviceCounter = 0;
    }
    
    @Override
    public int getActiveDeviceCount() {
        return (int) devices.values().stream()
                .filter(d -> d.getStatus() == SimulatedDevice.DeviceStatus.ONLINE)
                .count();
    }
}

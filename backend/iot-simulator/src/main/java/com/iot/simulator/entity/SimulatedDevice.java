package com.iot.simulator.entity;

import lombok.Data;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Data
public class SimulatedDevice implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private String deviceId;
    
    private String deviceCode;
    
    private String deviceName;
    
    private Long deviceTypeId;
    
    private String deviceTypeName;
    
    private DeviceStatus status;
    
    private List<SimulatedPoint> points = new ArrayList<>();
    
    private Long realDeviceId;
    
    public enum DeviceStatus {
        ONLINE, OFFLINE, ALERT
    }
}

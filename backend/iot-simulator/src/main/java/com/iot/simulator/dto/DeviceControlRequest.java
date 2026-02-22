package com.iot.simulator.dto;

import lombok.Data;
import java.util.Map;

@Data
public class DeviceControlRequest {
    
    private String action;
    
    private String deviceId;
    
    private Map<String, Object> parameters;
}

package com.iot.simulator.dto;

import lombok.Data;
import java.io.Serializable;

@Data
public class RealDeviceDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private Long id;
    
    private String deviceName;
    
    private String deviceCode;
    
    private String serialNumber;
    
    private Long deviceTypeId;
    
    private String status;
    
    private Long groupId;
    
    private Long locationId;
    
    private String description;
}

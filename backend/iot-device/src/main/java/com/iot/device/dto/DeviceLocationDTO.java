package com.iot.device.dto;

import lombok.Data;
import java.io.Serializable;

@Data
public class DeviceLocationDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private Long id;
    
    private String name;
    
    private Integer x;
    
    private Integer y;
    
    private String status;
    
    private String type;
}

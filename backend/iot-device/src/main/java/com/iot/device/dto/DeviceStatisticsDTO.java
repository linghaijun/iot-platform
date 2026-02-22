package com.iot.device.dto;

import lombok.Data;
import java.io.Serializable;

@Data
public class DeviceStatisticsDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private Long total;
    
    private Long online;
    
    private Long offline;
    
    private Long alert;
    
    private String totalChange;
    
    private String onlineChange;
    
    private String offlineChange;
    
    private String alertChange;
}

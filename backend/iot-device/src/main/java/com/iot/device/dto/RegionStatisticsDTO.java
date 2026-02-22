package com.iot.device.dto;

import lombok.Data;
import java.io.Serializable;

@Data
public class RegionStatisticsDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private String name;
    
    private Long count;
    
    private Integer percent;
}

package com.iot.alert.dto;

import lombok.Data;
import java.io.Serializable;

@Data
public class AlertStatisticsDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private Long total;
    
    private Long critical;
    
    private Long warning;
    
    private Long info;
    
    private Long unacknowledged;
}

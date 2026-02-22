package com.iot.simulator.entity;

import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class SimulatorConfig implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private String id;
    
    private String name;
    
    private Integer deviceCount;
    
    private Integer dataFrequencyMs;
    
    private SimulatorStatus status;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
    
    public enum SimulatorStatus {
        IDLE, RUNNING, PAUSED, STOPPED
    }
}

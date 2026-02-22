package com.iot.simulator.entity;

import lombok.Data;
import java.io.Serializable;

@Data
public class SimulatedPoint implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private String pointId;
    
    private String pointName;
    
    private String dataType;
    
    private String unit;
    
    private ValuePattern pattern;
    
    private Object minValue;
    
    private Object maxValue;
    
    private Object constantValue;
    
    private Double waveFrequency;
    
    private Double waveAmplitude;
    
    private Double waveOffset;
    
    private Double linearStep;
    
    private Object currentValue;
    
    public enum ValuePattern {
        CONSTANT, RANDOM, SINE_WAVE, LINEAR, STEP
    }
}

package com.iot.simulator.generator;

import com.iot.simulator.entity.SimulatedPoint;
import com.iot.simulator.entity.SimulatedPoint.ValuePattern;
import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ValueGenerator {
    
    private final Random random = new Random();
    
    private final Map<String, Double> phaseMap = new ConcurrentHashMap<>();
    
    private final Map<String, Double> linearValueMap = new ConcurrentHashMap<>();
    
    public Object generateValue(SimulatedPoint point) {
        ValuePattern pattern = point.getPattern();
        if (pattern == null) {
            pattern = ValuePattern.RANDOM;
        }
        
        return switch (pattern) {
            case CONSTANT -> generateConstantValue(point);
            case RANDOM -> generateRandomValue(point);
            case SINE_WAVE -> generateSineWaveValue(point);
            case LINEAR -> generateLinearValue(point);
            case STEP -> generateStepValue(point);
        };
    }
    
    private Object generateConstantValue(SimulatedPoint point) {
        return convertToDataType(point.getConstantValue(), point.getDataType());
    }
    
    private Object generateRandomValue(SimulatedPoint point) {
        String dataType = point.getDataType();
        double min = getDoubleValue(point.getMinValue(), 0);
        double max = getDoubleValue(point.getMaxValue(), 100);
        
        double value = min + random.nextDouble() * (max - min);
        
        return convertToDataType(value, dataType);
    }
    
    private Object generateSineWaveValue(SimulatedPoint point) {
        String key = point.getPointId();
        double frequency = point.getWaveFrequency() != null ? point.getWaveFrequency() : 1.0;
        double amplitude = point.getWaveAmplitude() != null ? point.getWaveAmplitude() : 50.0;
        double offset = point.getWaveOffset() != null ? point.getWaveOffset() : 50.0;
        
        double phase = phaseMap.compute(key, (k, v) -> v == null ? 0 : v + frequency * 0.1);
        
        double value = offset + amplitude * Math.sin(phase);
        
        return convertToDataType(value, point.getDataType());
    }
    
    private Object generateLinearValue(SimulatedPoint point) {
        String key = point.getPointId();
        double step = point.getLinearStep() != null ? point.getLinearStep() : 1.0;
        double min = getDoubleValue(point.getMinValue(), 0);
        double max = getDoubleValue(point.getMaxValue(), 100);
        
        double currentValue = linearValueMap.compute(key, (k, v) -> {
            if (v == null) return min;
            double next = v + step;
            if (next > max) return min;
            if (next < min) return max;
            return next;
        });
        
        return convertToDataType(currentValue, point.getDataType());
    }
    
    private Object generateStepValue(SimulatedPoint point) {
        String key = point.getPointId();
        double min = getDoubleValue(point.getMinValue(), 0);
        double max = getDoubleValue(point.getMaxValue(), 100);
        double step = point.getLinearStep() != null ? point.getLinearStep() : 10.0;
        
        double currentValue = linearValueMap.compute(key, (k, v) -> {
            if (v == null) return min;
            double next = v + step;
            if (next > max) return min;
            return next;
        });
        
        return convertToDataType(currentValue, point.getDataType());
    }
    
    private Object convertToDataType(Object value, String dataType) {
        if (value == null || dataType == null) {
            return value;
        }
        
        double doubleValue;
        if (value instanceof Number) {
            doubleValue = ((Number) value).doubleValue();
        } else {
            try {
                doubleValue = Double.parseDouble(value.toString());
            } catch (NumberFormatException e) {
                return value;
            }
        }
        
        return switch (dataType.toLowerCase()) {
            case "integer", "int" -> (int) Math.round(doubleValue);
            case "float", "double" -> doubleValue;
            case "boolean", "bool" -> doubleValue > 0.5;
            default -> value;
        };
    }
    
    private double getDoubleValue(Object value, double defaultValue) {
        if (value == null) return defaultValue;
        if (value instanceof Number) return ((Number) value).doubleValue();
        try {
            return Double.parseDouble(value.toString());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
    
    public void resetPhase(String pointId) {
        phaseMap.remove(pointId);
        linearValueMap.remove(pointId);
    }
    
    public void resetAllPhases() {
        phaseMap.clear();
        linearValueMap.clear();
    }
}

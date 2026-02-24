package com.iot.data.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.iot.data.service.DeviceShadowService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class DeviceShadowServiceImpl implements DeviceShadowService {

    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;

    private static final String SHADOW_KEY_PREFIX = "device:shadow:";
    private static final long SHADOW_EXPIRE_DAYS = 30;

    private String getShadowKey(Long deviceId) {
        return SHADOW_KEY_PREFIX + deviceId;
    }

    @Override
    public Map<String, Object> getDeviceShadow(Long deviceId) {
        String key = getShadowKey(deviceId);
        String jsonData = stringRedisTemplate.opsForValue().get(key);

        if (jsonData == null || jsonData.isEmpty()) {
            return new HashMap<>();
        }

        try {
            return objectMapper.readValue(jsonData, Map.class);
        } catch (JsonProcessingException e) {
            log.error("Failed to parse device shadow data for device {}: {}", deviceId, e.getMessage());
            return new HashMap<>();
        }
    }

    @Override
    public Map<Long, Map<String, Object>> getDeviceShadowBatch(List<Long> deviceIds) {
        Map<Long, Map<String, Object>> result = new HashMap<>();
        
        if (deviceIds == null || deviceIds.isEmpty()) {
            return result;
        }

        List<String> keys = deviceIds.stream()
                .map(this::getShadowKey)
                .toList();
        
        List<String> values = stringRedisTemplate.opsForValue().multiGet(keys);
        
        for (int i = 0; i < deviceIds.size(); i++) {
            Long deviceId = deviceIds.get(i);
            String jsonData = values != null && i < values.size() ? values.get(i) : null;
            
            if (jsonData != null && !jsonData.isEmpty()) {
                try {
                    result.put(deviceId, objectMapper.readValue(jsonData, Map.class));
                } catch (JsonProcessingException e) {
                    log.error("Failed to parse device shadow data for device {}: {}", deviceId, e.getMessage());
                    result.put(deviceId, new HashMap<>());
                }
            } else {
                result.put(deviceId, new HashMap<>());
            }
        }
        
        return result;
    }

    @Override
    public boolean updateDeviceShadow(Long deviceId, Map<String, Object> shadowData) {
        String key = getShadowKey(deviceId);
        try {
            String jsonData = objectMapper.writeValueAsString(shadowData);
            stringRedisTemplate.opsForValue().set(key, jsonData, SHADOW_EXPIRE_DAYS, TimeUnit.DAYS);
            log.debug("Updated device shadow for device {} in Redis", deviceId);
            return true;
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize device shadow data for device {}: {}", deviceId, e.getMessage());
            return false;
        }
    }

    @Override
    public boolean clearDeviceShadow(Long deviceId) {
        String key = getShadowKey(deviceId);
        Boolean deleted = stringRedisTemplate.delete(key);
        log.debug("Cleared device shadow for device {} in Redis, deleted: {}", deviceId, deleted);
        return Boolean.TRUE.equals(deleted);
    }
}

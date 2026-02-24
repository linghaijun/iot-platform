package com.iot.data.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.iot.common.constant.IotConstant;
import com.iot.data.dto.DeviceOnlineStatusDTO;
import com.iot.data.dto.DeviceStatusEventDTO;
import com.iot.data.service.DeviceOnlineStatusService;
import com.iot.data.service.DeviceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class DeviceOnlineStatusServiceImpl implements DeviceOnlineStatusService {

    private final StringRedisTemplate stringRedisTemplate;
    private final DeviceService deviceService;
    private final ObjectMapper objectMapper;

    private String getOnlineKey(Long deviceId) {
        return IotConstant.Redis.DEVICE_ONLINE_KEY_PREFIX + deviceId;
    }

    private String getEventsKey(Long deviceId) {
        return IotConstant.Redis.DEVICE_STATUS_EVENTS_KEY_PREFIX + deviceId;
    }

    @Override
    public void setOnline(Long deviceId) {
        String key = getOnlineKey(deviceId);
        long now = System.currentTimeMillis();
        
        Map<String, String> statusMap = new HashMap<>();
        statusMap.put("status", "online");
        statusMap.put("onlineTime", String.valueOf(now));
        statusMap.put("lastHeartbeat", String.valueOf(now));
        
        stringRedisTemplate.opsForHash().putAll(key, statusMap);
        
        recordStatusEvent(deviceId, "online", "connect");
        
        log.info("Device {} set online at {}", deviceId, now);
    }

    @Override
    public void setOffline(Long deviceId, String reason) {
        String key = getOnlineKey(deviceId);
        long now = System.currentTimeMillis();
        
        String onlineTimeStr = (String) stringRedisTemplate.opsForHash().get(key, "onlineTime");
        String currentDurationStr = (String) stringRedisTemplate.opsForHash().get(key, "onlineDuration");
        
        long currentDuration = currentDurationStr != null ? Long.parseLong(currentDurationStr) : 0;
        
        if (onlineTimeStr != null) {
            long onlineTime = Long.parseLong(onlineTimeStr);
            long sessionDuration = (now - onlineTime) / 1000;
            currentDuration += sessionDuration;
        }
        
        Map<String, String> statusMap = new HashMap<>();
        statusMap.put("status", "offline");
        statusMap.put("offlineTime", String.valueOf(now));
        statusMap.put("onlineDuration", String.valueOf(currentDuration));
        
        stringRedisTemplate.opsForHash().putAll(key, statusMap);
        
        recordStatusEvent(deviceId, "offline", reason);
        
        log.info("Device {} set offline at {}, reason: {}, total online duration: {}s", 
                deviceId, now, reason, currentDuration);
    }

    @Override
    public void updateHeartbeat(Long deviceId) {
        String key = getOnlineKey(deviceId);
        long now = System.currentTimeMillis();
        
        stringRedisTemplate.opsForHash().put(key, "lastHeartbeat", String.valueOf(now));
        
        log.debug("Device {} heartbeat updated at {}", deviceId, now);
    }

    @Override
    public DeviceOnlineStatusDTO getOnlineStatus(Long deviceId) {
        String key = getOnlineKey(deviceId);
        Map<Object, Object> entries = stringRedisTemplate.opsForHash().entries(key);
        
        if (entries.isEmpty()) {
            return null;
        }
        
        return buildDTO(deviceId, entries);
    }

    @Override
    public long getOnlineDuration(Long deviceId) {
        DeviceOnlineStatusDTO status = getOnlineStatus(deviceId);
        if (status == null) {
            return 0;
        }
        return status.calculateTotalOnlineDuration();
    }

    @Override
    public List<DeviceStatusEventDTO> getStatusHistory(Long deviceId, int limit) {
        String key = getEventsKey(deviceId);
        List<String> events = stringRedisTemplate.opsForList().range(key, 0, limit - 1);
        
        if (events == null || events.isEmpty()) {
            return Collections.emptyList();
        }
        
        List<DeviceStatusEventDTO> result = new ArrayList<>();
        for (String eventJson : events) {
            try {
                DeviceStatusEventDTO event = objectMapper.readValue(eventJson, DeviceStatusEventDTO.class);
                result.add(event);
            } catch (JsonProcessingException e) {
                log.error("Failed to parse status event: {}", eventJson, e);
            }
        }
        
        return result;
    }

    @Override
    public boolean isOnline(Long deviceId) {
        String key = getOnlineKey(deviceId);
        String status = (String) stringRedisTemplate.opsForHash().get(key, "status");
        return "online".equals(status);
    }

    @Override
    public List<Long> getOnlineDeviceIds() {
        List<Long> allDeviceIds = deviceService.getAllDeviceIds();
        
        List<Long> onlineDevices = new ArrayList<>();
        for (Long deviceId : allDeviceIds) {
            if (isOnline(deviceId)) {
                onlineDevices.add(deviceId);
            }
        }
        
        return onlineDevices;
    }

    @Override
    public Long getLastHeartbeat(Long deviceId) {
        String key = getOnlineKey(deviceId);
        String lastHeartbeatStr = (String) stringRedisTemplate.opsForHash().get(key, "lastHeartbeat");
        if (lastHeartbeatStr != null) {
            return Long.parseLong(lastHeartbeatStr);
        }
        return null;
    }

    @Override
    public boolean acquireLock() {
        String lockKey = IotConstant.Redis.DEVICE_STATUS_CHECK_LOCK_KEY;
        Boolean acquired = stringRedisTemplate.opsForValue()
                .setIfAbsent(lockKey, "locked", IotConstant.Redis.LOCK_EXPIRE_SECONDS, TimeUnit.SECONDS);
        return Boolean.TRUE.equals(acquired);
    }

    @Override
    public void releaseLock() {
        String lockKey = IotConstant.Redis.DEVICE_STATUS_CHECK_LOCK_KEY;
        stringRedisTemplate.delete(lockKey);
    }

    private void recordStatusEvent(Long deviceId, String status, String reason) {
        String key = getEventsKey(deviceId);
        
        DeviceStatusEventDTO event = DeviceStatusEventDTO.builder()
                .timestamp(System.currentTimeMillis())
                .status(status)
                .reason(reason)
                .build();
        
        try {
            String eventJson = objectMapper.writeValueAsString(event);
            stringRedisTemplate.opsForList().leftPush(key, eventJson);
            stringRedisTemplate.opsForList().trim(key, 0, IotConstant.Redis.STATUS_EVENTS_MAX_SIZE - 1);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize status event for device {}", deviceId, e);
        }
    }

    private DeviceOnlineStatusDTO buildDTO(Long deviceId, Map<Object, Object> entries) {
        DeviceOnlineStatusDTO dto = DeviceOnlineStatusDTO.builder()
                .deviceId(deviceId)
                .build();
        
        if (entries.get("status") != null) {
            dto.setStatus((String) entries.get("status"));
        }
        if (entries.get("onlineTime") != null) {
            dto.setOnlineTime(Long.parseLong((String) entries.get("onlineTime")));
        }
        if (entries.get("offlineTime") != null) {
            dto.setOfflineTime(Long.parseLong((String) entries.get("offlineTime")));
        }
        if (entries.get("lastHeartbeat") != null) {
            dto.setLastHeartbeat(Long.parseLong((String) entries.get("lastHeartbeat")));
        }
        if (entries.get("onlineDuration") != null) {
            dto.setOnlineDuration(Long.parseLong((String) entries.get("onlineDuration")));
        }
        
        if ("online".equals(dto.getStatus()) && dto.getOnlineTime() != null) {
            dto.setCurrentSessionDuration((System.currentTimeMillis() - dto.getOnlineTime()) / 1000);
        }
        
        return dto;
    }
}

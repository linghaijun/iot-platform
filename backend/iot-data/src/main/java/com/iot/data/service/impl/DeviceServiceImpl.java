package com.iot.data.service.impl;

import com.iot.common.constant.IotConstant;
import com.iot.data.service.DeviceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DeviceServiceImpl implements DeviceService {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public boolean updateDeviceStatus(Long deviceId, String status) {
        try {
            int updated = jdbcTemplate.update(
                "UPDATE device SET status = ?, update_time = NOW() WHERE id = ? AND deleted = 0",
                status, deviceId
            );
            return updated > 0;
        } catch (Exception e) {
            log.error("Failed to update device status for id: {}", deviceId, e);
            return false;
        }
    }
    
    @Override
    public boolean updateLastSeenTime(Long deviceId) {
        try {
            int updated = jdbcTemplate.update(
                "UPDATE device SET last_seen_time = NOW(), update_time = NOW() WHERE id = ? AND deleted = 0",
                deviceId
            );
            return updated > 0;
        } catch (Exception e) {
            log.error("Failed to update last seen time for device id: {}", deviceId, e);
            return false;
        }
    }
    
    @Override
    public List<Long> getAllDeviceIds() {
        return jdbcTemplate.queryForList(
            "SELECT id FROM device WHERE deleted = 0",
            Long.class
        );
    }
    
    @Override
    public List<Long> getOnlineDeviceIdsFromDb() {
        return jdbcTemplate.queryForList(
            "SELECT id FROM device WHERE status = ? AND deleted = 0",
            Long.class,
            IotConstant.Device.STATUS_ONLINE
        );
    }
}

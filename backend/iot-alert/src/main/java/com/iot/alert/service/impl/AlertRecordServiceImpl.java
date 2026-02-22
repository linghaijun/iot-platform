package com.iot.alert.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.iot.alert.dto.AlertStatisticsDTO;
import com.iot.alert.entity.AlertRecord;
import com.iot.alert.entity.AlertRule;
import com.iot.alert.mapper.AlertRecordMapper;
import com.iot.alert.service.AlertRecordService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AlertRecordServiceImpl extends ServiceImpl<AlertRecordMapper, AlertRecord> implements AlertRecordService {
    
    @Override
    public IPage<AlertRecord> pageAlertRecord(int pageNum, int pageSize, String status, String severity, Long deviceId) {
        Page<AlertRecord> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<AlertRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(status != null, AlertRecord::getStatus, status)
               .eq(severity != null, AlertRecord::getSeverity, severity)
               .eq(deviceId != null, AlertRecord::getDeviceId, deviceId)
               .orderByDesc(AlertRecord::getTriggerTime);
        return page(page, wrapper);
    }
    
    @Override
    public boolean createAlertRecord(AlertRecord record) {
        record.setStatus("Triggered");
        record.setTriggerTime(LocalDateTime.now());
        return save(record);
    }
    
    @Override
    public boolean acknowledgeAlert(Long id, Long userId) {
        AlertRecord record = getById(id);
        if (record != null && "Triggered".equals(record.getStatus())) {
            record.setStatus("Acknowledged");
            record.setAcknowledgeTime(LocalDateTime.now());
            record.setAcknowledgeBy(userId);
            return updateById(record);
        }
        return false;
    }
    
    @Override
    public boolean recoverAlert(Long id) {
        AlertRecord record = getById(id);
        if (record != null && "Triggered".equals(record.getStatus())) {
            record.setStatus("Recovered");
            record.setRecoverTime(LocalDateTime.now());
            return updateById(record);
        }
        return false;
    }
    
    @Override
    public boolean closeAlert(Long id) {
        AlertRecord record = getById(id);
        if (record != null) {
            record.setStatus("Closed");
            record.setCloseTime(LocalDateTime.now());
            return updateById(record);
        }
        return false;
    }
    
    @Override
    public List<AlertRecord> getRecentAlerts(int limit) {
        LambdaQueryWrapper<AlertRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(AlertRecord::getTriggerTime);
        Page<AlertRecord> page = new Page<>(1, limit, false);
        IPage<AlertRecord> result = page(page, wrapper);
        return result.getRecords();
    }
    
    @Override
    public AlertStatisticsDTO getAlertStatistics() {
        AlertStatisticsDTO dto = new AlertStatisticsDTO();
        
        long total = count();
        long critical = count(new LambdaQueryWrapper<AlertRecord>().eq(AlertRecord::getSeverity, "Critical"));
        long warning = count(new LambdaQueryWrapper<AlertRecord>().eq(AlertRecord::getSeverity, "Warning"));
        long info = count(new LambdaQueryWrapper<AlertRecord>().eq(AlertRecord::getSeverity, "Info"));
        long unacknowledged = count(new LambdaQueryWrapper<AlertRecord>().eq(AlertRecord::getStatus, "Triggered"));
        
        dto.setTotal(total);
        dto.setCritical(critical);
        dto.setWarning(warning);
        dto.setInfo(info);
        dto.setUnacknowledged(unacknowledged);
        
        return dto;
    }
}

package com.iot.alert.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.iot.alert.dto.AlertStatisticsDTO;
import com.iot.alert.entity.AlertRecord;

import java.util.List;

public interface AlertRecordService extends IService<AlertRecord> {
    
    IPage<AlertRecord> pageAlertRecord(int pageNum, int pageSize, String status, String severity, Long deviceId);
    
    boolean createAlertRecord(AlertRecord record);
    
    boolean acknowledgeAlert(Long id, Long userId);
    
    boolean recoverAlert(Long id);
    
    boolean closeAlert(Long id);
    
    List<AlertRecord> getRecentAlerts(int limit);
    
    AlertStatisticsDTO getAlertStatistics();
}

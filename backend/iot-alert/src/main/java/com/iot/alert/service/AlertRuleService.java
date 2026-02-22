package com.iot.alert.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.iot.alert.entity.AlertRule;
import com.iot.alert.entity.AlertRecord;

public interface AlertRuleService extends IService<AlertRule> {
    
    IPage<AlertRule> pageAlertRule(int pageNum, int pageSize, String ruleName, String ruleType, Boolean enabled);
    
    boolean createAlertRule(AlertRule alertRule);
    
    boolean updateAlertRule(AlertRule alertRule);
    
    boolean deleteAlertRule(Long id);
    
    void evaluateThresholdRule(AlertRule rule, String deviceId, String pointId, Object value);
}

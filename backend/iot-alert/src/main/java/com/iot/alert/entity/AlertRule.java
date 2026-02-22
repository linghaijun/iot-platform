package com.iot.alert.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("alert_rule")
public class AlertRule implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    private String ruleName;
    
    private String ruleType;
    
    private Long deviceTypeId;
    
    private Long deviceId;
    
    private String pointIdentifier;
    
    private String conditionType;
    
    private BigDecimal thresholdValue;
    
    private BigDecimal trendRate;
    
    private Integer timeWindow;
    
    private String severity;
    
    private Integer duration;
    
    private Boolean enabled;
    
    private String notificationChannels;
    
    private String description;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer deleted;
}

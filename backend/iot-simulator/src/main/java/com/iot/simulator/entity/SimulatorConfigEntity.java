package com.iot.simulator.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("simulator_config")
public class SimulatorConfigEntity implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    private String name;
    
    private Integer deviceCount;
    
    private Integer dataFrequencyMs;
    
    @TableField("device_type_id")
    private Long deviceTypeId;
    
    @TableField("point_configs")
    private String pointConfigs;
    
    @TableField("device_ids")
    private String deviceIds;
    
    private String status;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer deleted;
}

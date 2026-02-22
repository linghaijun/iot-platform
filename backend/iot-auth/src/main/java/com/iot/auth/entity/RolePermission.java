package com.iot.auth.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("sys_role_permission")
public class RolePermission implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    @TableField("role_id")
    private Long roleId;
    
    @TableField("permission_id")
    private Long permissionId;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}

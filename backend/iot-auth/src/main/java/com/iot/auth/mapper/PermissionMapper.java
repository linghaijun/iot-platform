package com.iot.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.iot.auth.entity.Permission;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PermissionMapper extends BaseMapper<Permission> {
}

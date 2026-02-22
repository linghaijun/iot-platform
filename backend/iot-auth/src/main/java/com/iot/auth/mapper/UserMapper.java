package com.iot.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.iot.auth.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface UserMapper extends BaseMapper<User> {
    
    @Select("SELECT * FROM sys_user WHERE username = #{username} AND deleted = 0")
    User findByUsername(String username);
    
    @Select("SELECT p.* FROM sys_permission p " +
            "INNER JOIN sys_role_permission rp ON p.id = rp.permission_id " +
            "INNER JOIN sys_role r ON rp.role_id = r.id " +
            "INNER JOIN sys_user u ON u.role_id = r.id " +
            "WHERE u.id = #{userId} AND p.deleted = 0")
    List<String> findPermissionsByUserId(Long userId);
}

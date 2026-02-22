package com.iot.auth.dto;

import lombok.Data;

@Data
public class UserUpdateRequest {
    
    private String email;
    
    private String phone;
    
    private String nickname;
    
    private String avatar;
    
    private Long roleId;
    
    private Integer status;
}

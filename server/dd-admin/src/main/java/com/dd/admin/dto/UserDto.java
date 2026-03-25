package com.dd.admin.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户响应 DTO，不含密码字段
 */
@Data
public class UserDto {
    private Long id;
    private String username;
    private String nickname;
    private String email;
    private Boolean enabled;
    /** 角色名列表 */
    private List<String> roles;
    private LocalDateTime createdAt;
}

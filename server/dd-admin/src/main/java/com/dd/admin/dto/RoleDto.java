package com.dd.admin.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 角色 DTO
 */
@Data
public class RoleDto {
    private Long id;

    @NotBlank(message = "角色名不能为空")
    private String name;

    private String description;
}

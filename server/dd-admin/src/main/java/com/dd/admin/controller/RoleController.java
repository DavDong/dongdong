package com.dd.admin.controller;

import com.dd.admin.common.R;
import com.dd.admin.dto.RoleDto;
import com.dd.admin.service.RoleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 角色管理控制器，仅 ADMIN 角色可访问
 */
@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class RoleController {

    private final RoleService roleService;

    /**
     * 获取全部角色列表
     */
    @GetMapping
    public R<List<RoleDto>> list() {
        return R.ok(roleService.list());
    }

    /**
     * 创建角色
     */
    @PostMapping
    public R<RoleDto> create(@RequestBody @Valid RoleDto dto) {
        return R.ok(roleService.create(dto));
    }

    /**
     * 更新角色
     */
    @PutMapping("/{id}")
    public R<RoleDto> update(@PathVariable Long id, @RequestBody @Valid RoleDto dto) {
        return R.ok(roleService.update(id, dto));
    }

    /**
     * 删除角色
     */
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        roleService.delete(id);
        return R.ok();
    }
}

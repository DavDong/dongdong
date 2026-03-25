package com.dd.admin.controller;

import com.dd.admin.common.R;
import com.dd.admin.dto.PageResult;
import com.dd.admin.dto.UserCreateRequest;
import com.dd.admin.dto.UserDto;
import com.dd.admin.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 用户管理控制器，仅 ADMIN 角色可访问
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

    private final UserService userService;

    /**
     * 分页查询用户列表，支持关键字搜索
     */
    @GetMapping
    public R<PageResult<UserDto>> list(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return R.ok(userService.page(keyword, page, size));
    }

    /**
     * 根据 ID 获取用户详情
     */
    @GetMapping("/{id}")
    public R<UserDto> detail(@PathVariable Long id) {
        return R.ok(userService.getById(id));
    }

    /**
     * 创建用户
     */
    @PostMapping
    public R<UserDto> create(@RequestBody @Valid UserCreateRequest request) {
        return R.ok(userService.create(request));
    }

    /**
     * 更新用户信息
     */
    @PutMapping("/{id}")
    public R<UserDto> update(@PathVariable Long id, @RequestBody @Valid UserCreateRequest request) {
        return R.ok(userService.update(id, request));
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        userService.delete(id);
        return R.ok();
    }
}

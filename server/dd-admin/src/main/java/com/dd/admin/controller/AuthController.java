package com.dd.admin.controller;

import com.dd.admin.common.R;
import com.dd.admin.dto.LoginRequest;
import com.dd.admin.dto.RegisterRequest;
import com.dd.admin.dto.UserDto;
import com.dd.admin.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 认证控制器：登录、注册、获取当前用户
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    /**
     * 登录，返回 token + 用户信息
     */
    @PostMapping("/login")
    public R<Map<String, Object>> login(@RequestBody @Valid LoginRequest request) {
        return R.ok(userService.login(request));
    }

    /**
     * 注册新用户
     */
    @PostMapping("/register")
    public R<UserDto> register(@RequestBody @Valid RegisterRequest request) {
        return R.ok(userService.register(request));
    }

    /**
     * 获取当前登录用户信息
     */
    @GetMapping("/me")
    public R<UserDto> me(Authentication authentication) {
        return R.ok(userService.getCurrentUser(authentication.getName()));
    }
}

package com.dd.admin.service;

import com.dd.admin.common.BizException;
import com.dd.admin.config.JwtUtil;
import com.dd.admin.dto.*;
import com.dd.admin.entity.Role;
import com.dd.admin.entity.User;
import com.dd.admin.repository.RoleRepository;
import com.dd.admin.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 用户业务逻辑层
 */
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    /**
     * 分页查询用户，支持按用户名关键字搜索
     */
    public PageResult<UserDto> page(String keyword, int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size);
        Page<User> userPage;
        if (keyword != null && !keyword.isBlank()) {
            userPage = userRepository.findByUsernameContaining(keyword, pageRequest);
        } else {
            userPage = userRepository.findAll(pageRequest);
        }
        List<UserDto> list = userPage.getContent().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
        return new PageResult<>(list, userPage.getTotalElements(), page, size);
    }

    /**
     * 根据 ID 获取用户详情
     */
    public UserDto getById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BizException(400, "用户不存在"));
        return toDto(user);
    }

    /**
     * 创建用户
     */
    public UserDto create(UserCreateRequest dto) {
        // 创建时密码必填，手动校验（因 DTO 与更新接口共用，注解已移除）
        if (dto.getPassword() == null || dto.getPassword().isBlank()) {
            throw new BizException(400, "密码不能为空");
        }
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new BizException(400, "用户名已存在");
        }
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setNickname(dto.getNickname());
        user.setEmail(dto.getEmail());
        // 如果传了角色 ID，查询并设置角色
        if (dto.getRoleIds() != null && !dto.getRoleIds().isEmpty()) {
            Set<Role> roles = new HashSet<>(roleRepository.findAllById(dto.getRoleIds()));
            user.setRoles(roles);
        }
        return toDto(userRepository.save(user));
    }

    /**
     * 更新用户信息
     */
    public UserDto update(Long id, UserCreateRequest dto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BizException(400, "用户不存在"));
        user.setNickname(dto.getNickname());
        user.setEmail(dto.getEmail());
        // 如果传了新密码，更新密码
        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
        // 如果传了角色 ID，更新角色
        if (dto.getRoleIds() != null && !dto.getRoleIds().isEmpty()) {
            Set<Role> roles = new HashSet<>(roleRepository.findAllById(dto.getRoleIds()));
            user.setRoles(roles);
        }
        return toDto(userRepository.save(user));
    }

    /**
     * 删除用户
     */
    public void delete(Long id) {
        if (!userRepository.existsById(id)) {
            throw new BizException(400, "用户不存在");
        }
        userRepository.deleteById(id);
    }

    /**
     * 用户登录，返回 token 和用户信息
     */
    public Map<String, Object> login(LoginRequest dto) {
        // 根据用户名查找用户
        User user = userRepository.findByUsername(dto.getUsername())
                .orElseThrow(() -> new BizException(400, "用户名或密码错误"));
        // 校验密码
        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BizException(400, "用户名或密码错误");
        }
        // 检查账号状态
        if (!Boolean.TRUE.equals(user.getEnabled())) {
            throw new BizException(400, "账号已被禁用");
        }
        // 生成 JWT token
        List<String> roleNames = user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toList());
        String token = jwtUtil.generateToken(user.getUsername(), roleNames);

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", toDto(user));
        return result;
    }

    /**
     * 用户注册，默认分配 USER 角色
     */
    public UserDto register(RegisterRequest dto) {
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new BizException(400, "用户名已存在");
        }
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setNickname(dto.getNickname());
        user.setEmail(dto.getEmail());
        // 默认分配 USER 角色
        roleRepository.findByName("USER").ifPresent(role -> {
            Set<Role> roles = new HashSet<>();
            roles.add(role);
            user.setRoles(roles);
        });
        return toDto(userRepository.save(user));
    }

    /**
     * 根据用户名获取当前用户信息
     */
    public UserDto getCurrentUser(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new BizException(400, "用户不存在"));
        return toDto(user);
    }

    /**
     * User 实体转 UserDto，将角色 Set 转为角色名列表
     */
    private UserDto toDto(User user) {
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setNickname(user.getNickname());
        dto.setEmail(user.getEmail());
        dto.setEnabled(user.getEnabled());
        dto.setCreatedAt(user.getCreatedAt());
        // 将 Set<Role> 转为角色名列表
        if (user.getRoles() != null) {
            dto.setRoles(user.getRoles().stream()
                    .map(Role::getName)
                    .collect(Collectors.toList()));
        } else {
            dto.setRoles(Collections.emptyList());
        }
        return dto;
    }
}

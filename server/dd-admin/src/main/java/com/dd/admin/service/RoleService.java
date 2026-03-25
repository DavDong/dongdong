package com.dd.admin.service;

import com.dd.admin.common.BizException;
import com.dd.admin.dto.RoleDto;
import com.dd.admin.entity.Role;
import com.dd.admin.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 角色业务逻辑层
 */
@Service
@RequiredArgsConstructor
public class RoleService {

    private final RoleRepository roleRepository;

    /**
     * 查询所有角色
     */
    public List<RoleDto> list() {
        return roleRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    /**
     * 创建角色，角色名不可重复
     */
    public RoleDto create(RoleDto dto) {
        if (roleRepository.existsByName(dto.getName())) {
            throw new BizException(400, "角色名已存在");
        }
        Role role = new Role();
        role.setName(dto.getName());
        role.setDescription(dto.getDescription());
        return toDto(roleRepository.save(role));
    }

    /**
     * 更新角色信息
     */
    public RoleDto update(Long id, RoleDto dto) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new BizException(400, "角色不存在"));
        role.setName(dto.getName());
        role.setDescription(dto.getDescription());
        return toDto(roleRepository.save(role));
    }

    /**
     * 删除角色
     */
    public void delete(Long id) {
        if (!roleRepository.existsById(id)) {
            throw new BizException(400, "角色不存在");
        }
        roleRepository.deleteById(id);
    }

    /**
     * Role 实体转 RoleDto
     */
    private RoleDto toDto(Role role) {
        RoleDto dto = new RoleDto();
        dto.setId(role.getId());
        dto.setName(role.getName());
        dto.setDescription(role.getDescription());
        return dto;
    }
}

package com.dd.admin.init;

import com.dd.admin.entity.Role;
import com.dd.admin.entity.User;
import com.dd.admin.repository.RoleRepository;
import com.dd.admin.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${admin.default-password:admin123}")
    private String adminDefaultPassword;

    @Override
    public void run(String... args) {
        // 初始化 ADMIN 角色
        Role adminRole = roleRepository.findByName("ADMIN").orElseGet(() -> {
            Role role = new Role();
            role.setName("ADMIN");
            role.setDescription("系统管理员");
            log.info("初始化角色: ADMIN");
            return roleRepository.save(role);
        });

        // 初始化 USER 角色
        roleRepository.findByName("USER").orElseGet(() -> {
            Role role = new Role();
            role.setName("USER");
            role.setDescription("普通用户");
            log.info("初始化角色: USER");
            return roleRepository.save(role);
        });

        // 初始化管理员账号
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode(adminDefaultPassword));
            admin.setNickname("管理员");
            admin.setEmail("admin@dd.com");
            admin.setEnabled(true);
            admin.setRoles(new HashSet<>(Set.of(adminRole)));
            userRepository.save(admin);
            log.info("初始化管理员账号: admin");
        }
    }
}

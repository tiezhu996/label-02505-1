package com.lab.auth.config;

import com.lab.auth.entity.SysUser;
import com.lab.auth.entity.SysUserRole;
import com.lab.auth.mapper.SysUserMapper;
import com.lab.auth.mapper.SysUserRoleMapper;
import com.lab.auth.util.PasswordUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 数据初始化器 - 初始化测试用户
 */
@Component
public class DataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private SysUserRoleMapper userRoleMapper;

    @Override
    public void run(ApplicationArguments args) {
        initTestUsers();
    }

    private void initTestUsers() {
        // 初始化管理员用户
        if (userMapper.findByUsername("admin") == null) {
            log.info("初始化管理员用户: admin");
            createUser("admin", "admin123", "管理员", "admin@lab.com", 1L);
        }

        // 初始化普通用户
        if (userMapper.findByUsername("user") == null) {
            log.info("初始化普通用户: user");
            createUser("user", "user123", "普通用户", "user@lab.com", 2L);
        }

        // 初始化审计员用户
        if (userMapper.findByUsername("auditor") == null) {
            log.info("初始化审计员用户: auditor");
            createUser("auditor", "auditor123", "审计员", "auditor@lab.com", 3L);
        }

        log.info("测试用户初始化完成!");
        log.info("===========================================");
        log.info("  测试账号:");
        log.info("  管理员: admin / admin123");
        log.info("  普通用户: user / user123");
        log.info("  审计员: auditor / auditor123");
        log.info("===========================================");
    }

    private void createUser(String username, String password, String nickname, String email, Long roleId) {
        // 创建用户
        SysUser user = new SysUser();
        user.setUsername(username);
        user.setNickname(nickname);
        user.setEmail(email);
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());

        // 加密密码
        String salt = PasswordUtil.generateSalt();
        String encryptedPassword = PasswordUtil.encryptPassword(password, salt);
        user.setSalt(salt);
        user.setPassword(encryptedPassword);

        userMapper.insert(user);

        // 分配角色
        SysUserRole userRole = new SysUserRole();
        userRole.setUserId(user.getId());
        userRole.setRoleId(roleId);
        userRoleMapper.insert(userRole);
    }
}

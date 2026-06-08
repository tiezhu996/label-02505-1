package com.lab.auth.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lab.auth.entity.SysUser;
import com.lab.auth.entity.SysUserRole;
import com.lab.auth.mapper.SysUserMapper;
import com.lab.auth.mapper.SysUserRoleMapper;
import com.lab.auth.service.UserService;
import com.lab.auth.util.JwtUtil;
import com.lab.auth.util.PasswordUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class UserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements UserService {

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private SysUserRoleMapper userRoleMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public Map<String, Object> login(String username, String password) {
        // 查询用户
        SysUser user = userMapper.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户名或密码错误");
        }

        // 验证密码
        if (!PasswordUtil.verifyPassword(password, user.getSalt(), user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }

        // 检查状态
        if (user.getStatus() == 0) {
            throw new RuntimeException("账户已被禁用");
        }

        // 生成Token
        String token = jwtUtil.createToken(user.getId(), user.getUsername());

        // 获取角色和权限
        List<String> roles = userMapper.findRolesByUserId(user.getId());
        List<String> permissions = userMapper.findPermissionsByUserId(user.getId());

        // 构建返回数据
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);

        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("username", user.getUsername());
        userInfo.put("nickname", user.getNickname());
        userInfo.put("email", user.getEmail());
        userInfo.put("roles", roles);
        userInfo.put("permissions", permissions);
        result.put("user", userInfo);

        return result;
    }

    @Override
    public Map<String, Object> getUserInfo(Long userId) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        List<String> roles = userMapper.findRolesByUserId(userId);
        List<String> permissions = userMapper.findPermissionsByUserId(userId);

        Map<String, Object> result = new HashMap<>();
        result.put("id", user.getId());
        result.put("username", user.getUsername());
        result.put("nickname", user.getNickname());
        result.put("email", user.getEmail());
        result.put("roles", roles);
        result.put("permissions", permissions);

        return result;
    }

    @Override
    public SysUser findByUsername(String username) {
        return userMapper.findByUsername(username);
    }

    @Override
    public List<SysUser> getUserList() {
        List<SysUser> users = userMapper.selectList(null);
        for (SysUser user : users) {
            user.setPassword(null);
            user.setSalt(null);
            user.setRoles(userMapper.findRoleListByUserId(user.getId()));
            user.setPermissions(userMapper.findPermissionsByUserId(user.getId()));
        }
        return users;
    }

    @Override
    @Transactional
    public SysUser createUser(String username, String password, String nickname, String email, List<Long> roleIds) {
        // 检查用户名是否存在
        if (userMapper.findByUsername(username) != null) {
            throw new RuntimeException("用户名已存在");
        }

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
        if (roleIds != null && !roleIds.isEmpty()) {
            for (Long roleId : roleIds) {
                SysUserRole userRole = new SysUserRole();
                userRole.setUserId(user.getId());
                userRole.setRoleId(roleId);
                userRoleMapper.insert(userRole);
            }
        }

        user.setPassword(null);
        user.setSalt(null);
        user.setRoles(userMapper.findRoleListByUserId(user.getId()));
        user.setPermissions(userMapper.findPermissionsByUserId(user.getId()));
        return user;
    }

    @Override
    @Transactional
    public SysUser updateUser(Long id, String nickname, String email, List<Long> roleIds, Integer status) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        user.setNickname(nickname);
        user.setEmail(email);
        if (status != null) {
            user.setStatus(status);
        }
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);

        // 更新角色
        if (roleIds != null) {
            userRoleMapper.deleteByUserId(id);
            for (Long roleId : roleIds) {
                SysUserRole userRole = new SysUserRole();
                userRole.setUserId(id);
                userRole.setRoleId(roleId);
                userRoleMapper.insert(userRole);
            }
        }

        user.setPassword(null);
        user.setSalt(null);
        user.setRoles(userMapper.findRoleListByUserId(id));
        user.setPermissions(userMapper.findPermissionsByUserId(id));
        return user;
    }

    @Override
    @Transactional
    public boolean deleteUser(Long id) {
        // 删除用户角色关联
        userRoleMapper.deleteByUserId(id);
        // 删除用户
        return userMapper.deleteById(id) > 0;
    }
}

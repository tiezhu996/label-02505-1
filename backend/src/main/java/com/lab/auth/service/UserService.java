package com.lab.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lab.auth.entity.SysUser;

import java.util.List;
import java.util.Map;

public interface UserService extends IService<SysUser> {

    /**
     * 用户登录
     */
    Map<String, Object> login(String username, String password);

    /**
     * 获取用户信息（含角色和权限）
     */
    Map<String, Object> getUserInfo(Long userId);

    /**
     * 根据用户名查找用户
     */
    SysUser findByUsername(String username);

    /**
     * 获取用户列表
     */
    List<SysUser> getUserList();

    /**
     * 创建用户
     */
    SysUser createUser(String username, String password, String nickname, String email, List<Long> roleIds);

    /**
     * 更新用户
     */
    SysUser updateUser(Long id, String nickname, String email, List<Long> roleIds, Integer status);

    /**
     * 删除用户
     */
    boolean deleteUser(Long id);
}

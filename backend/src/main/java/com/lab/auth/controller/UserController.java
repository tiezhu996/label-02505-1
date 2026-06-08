package com.lab.auth.controller;

import com.lab.auth.entity.SysUser;
import com.lab.auth.service.AuditLogService;
import com.lab.auth.service.UserService;
import com.lab.auth.util.Result;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.authz.annotation.RequiresAuthentication;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.apache.shiro.authz.annotation.RequiresRoles;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user")
@RequiresAuthentication
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private AuditLogService auditLogService;

    /**
     * 获取用户列表
     */
    @GetMapping("/list")
    @RequiresPermissions("user:view")
    public Result<List<SysUser>> getUserList() {
        List<SysUser> users = userService.getUserList();
        return Result.success(users);
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }

    private SysUser getCurrentUser() {
        return (SysUser) SecurityUtils.getSubject().getPrincipal();
    }

    /**
     * 创建用户
     */
    @PostMapping
    @RequiresPermissions("user:create")
    public Result<SysUser> createUser(@Valid @RequestBody CreateUserRequest request, HttpServletRequest httpRequest) {
        try {
            SysUser user = userService.createUser(
                    request.getUsername(),
                    request.getPassword(),
                    request.getNickname(),
                    request.getEmail(),
                    request.getRoleIds()
            );
            SysUser currentUser = getCurrentUser();
            auditLogService.log(
                    currentUser.getId(),
                    currentUser.getUsername(),
                    "CREATE_USER",
                    "USER",
                    String.valueOf(user.getId()),
                    "创建用户: " + user.getUsername(),
                    getClientIp(httpRequest)
            );
            return Result.success("创建成功", user);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新用户
     */
    @PutMapping("/{id}")
    @RequiresPermissions("user:update")
    public Result<SysUser> updateUser(@PathVariable Long id, @Valid @RequestBody UpdateUserRequest request, HttpServletRequest httpRequest) {
        try {
            SysUser user = userService.updateUser(id, request.getNickname(), request.getEmail(), request.getRoleIds(), request.getStatus());
            SysUser currentUser = getCurrentUser();
            auditLogService.log(
                    currentUser.getId(),
                    currentUser.getUsername(),
                    "UPDATE_USER",
                    "USER",
                    String.valueOf(id),
                    "更新用户: " + user.getUsername(),
                    getClientIp(httpRequest)
            );
            return Result.success("更新成功", user);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/{id}")
    @RequiresPermissions("user:delete")
    @RequiresRoles("ADMIN")
    public Result<Void> deleteUser(@PathVariable Long id, HttpServletRequest httpRequest) {
        try {
            SysUser user = userService.getById(id);
            String username = user != null ? user.getUsername() : String.valueOf(id);
            userService.deleteUser(id);
            SysUser currentUser = getCurrentUser();
            auditLogService.log(
                    currentUser.getId(),
                    currentUser.getUsername(),
                    "DELETE_USER",
                    "USER",
                    String.valueOf(id),
                    "删除用户: " + username,
                    getClientIp(httpRequest)
            );
            return Result.success("删除成功", null);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取单个用户信息
     */
    @GetMapping("/{id}")
    @RequiresPermissions("user:view")
    public Result<SysUser> getUser(@PathVariable Long id) {
        SysUser user = userService.getById(id);
        if (user != null) {
            user.setPassword(null);
            user.setSalt(null);
        }
        return Result.success(user);
    }

    @Getter
    @Setter
    public static class CreateUserRequest {
        @NotBlank(message = "用户名不能为空")
        @Size(min = 3, max = 20, message = "用户名长度必须在3-20个字符之间")
        private String username;

        @NotBlank(message = "密码不能为空")
        @Size(min = 6, max = 20, message = "密码长度必须在6-20个字符之间")
        private String password;

        private String nickname;
        private String email;
        private List<Long> roleIds;

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public String getNickname() {
            return nickname;
        }

        public void setNickname(String nickname) {
            this.nickname = nickname;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public List<Long> getRoleIds() {
            return roleIds;
        }

        public void setRoleIds(List<Long> roleIds) {
            this.roleIds = roleIds;
        }
    }

    @Getter
    @Setter
    public static class UpdateUserRequest {
        private String nickname;
        private String email;
        private List<Long> roleIds;
        private Integer status;

        public String getNickname() {
            return nickname;
        }

        public void setNickname(String nickname) {
            this.nickname = nickname;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public List<Long> getRoleIds() {
            return roleIds;
        }

        public void setRoleIds(List<Long> roleIds) {
            this.roleIds = roleIds;
        }

        public Integer getStatus() {
            return status;
        }

        public void setStatus(Integer status) {
            this.status = status;
        }
    }
}

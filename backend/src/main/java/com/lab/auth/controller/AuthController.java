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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private AuditLogService auditLogService;

    private String getIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        try {
            Map<String, Object> result = userService.login(request.getUsername(), request.getPassword());
            auditLogService.log(request.getUsername(), "auth:login", request.getUsername(), "用户登录", getIp(httpRequest));
            return Result.success("登录成功", result);
        } catch (RuntimeException e) {
            return Result.unauthorized(e.getMessage());
        }
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/info")
    @RequiresAuthentication
    public Result<Map<String, Object>> getUserInfo() {
        SysUser user = (SysUser) SecurityUtils.getSubject().getPrincipal();
        Map<String, Object> userInfo = userService.getUserInfo(user.getId());
        return Result.success(userInfo);
    }

    /**
     * 用户登出
     */
    @PostMapping("/logout")
    @RequiresAuthentication
    public Result<Void> logout() {
        SecurityUtils.getSubject().logout();
        return Result.success("登出成功", null);
    }

    @Getter
    @Setter
    public static class LoginRequest {
        @NotBlank(message = "用户名不能为空")
        @Size(min = 3, max = 20, message = "用户名长度必须在3-20个字符之间")
        private String username;

        @NotBlank(message = "密码不能为空")
        @Size(min = 6, max = 20, message = "密码长度必须在6-20个字符之间")
        private String password;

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
    }
}

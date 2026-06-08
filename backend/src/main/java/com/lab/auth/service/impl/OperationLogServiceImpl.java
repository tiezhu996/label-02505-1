package com.lab.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lab.auth.entity.SysOperationLog;
import com.lab.auth.entity.SysUser;
import com.lab.auth.mapper.SysOperationLogMapper;
import com.lab.auth.service.OperationLogService;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.subject.Subject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OperationLogServiceImpl implements OperationLogService {

    private static final Logger log = LoggerFactory.getLogger(OperationLogServiceImpl.class);

    @Autowired
    private SysOperationLogMapper logMapper;

    @Override
    public void record(String action, String target, String detail) {
        try {
            SysOperationLog entity = new SysOperationLog();
            entity.setAction(action);
            entity.setTarget(target);
            entity.setDetail(detail);
            entity.setCreateTime(LocalDateTime.now());

            // 提取当前用户
            try {
                Subject subject = SecurityUtils.getSubject();
                Object principal = subject.getPrincipal();
                if (principal instanceof SysUser) {
                    SysUser user = (SysUser) principal;
                    entity.setUserId(user.getId());
                    entity.setUsername(user.getUsername());
                }
            } catch (Exception ignored) {
                // 未登录场景（如登录失败）保持 user 字段为空
            }

            // 提取请求 IP
            entity.setIp(extractIp());

            logMapper.insert(entity);
        } catch (Exception e) {
            log.warn("记录操作日志失败: {}", e.getMessage());
        }
    }

    @Override
    public List<SysOperationLog> list() {
        QueryWrapper<SysOperationLog> wrapper = new QueryWrapper<>();
        wrapper.orderByDesc("create_time");
        return logMapper.selectList(wrapper);
    }

    private String extractIp() {
        try {
            ServletRequestAttributes attrs =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs == null) {
                return null;
            }
            HttpServletRequest request = attrs.getRequest();
            String ip = request.getHeader("X-Forwarded-For");
            if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
                int idx = ip.indexOf(',');
                return idx > 0 ? ip.substring(0, idx).trim() : ip;
            }
            ip = request.getHeader("X-Real-IP");
            if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
                return ip;
            }
            return request.getRemoteAddr();
        } catch (Exception e) {
            return null;
        }
    }
}

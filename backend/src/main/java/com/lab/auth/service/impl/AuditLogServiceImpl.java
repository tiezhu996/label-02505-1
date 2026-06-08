package com.lab.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lab.auth.entity.SysAuditLog;
import com.lab.auth.mapper.SysAuditLogMapper;
import com.lab.auth.service.AuditLogService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuditLogServiceImpl extends ServiceImpl<SysAuditLogMapper, SysAuditLog> implements AuditLogService {

    @Override
    public void log(Long userId, String username, String action, String targetType, String targetId, String detail, String ipAddress) {
        SysAuditLog log = new SysAuditLog();
        log.setUserId(userId);
        log.setUsername(username);
        log.setAction(action);
        log.setTargetType(targetType);
        log.setTargetId(targetId);
        log.setDetail(detail);
        log.setIpAddress(ipAddress);
        baseMapper.insert(log);
    }

    @Override
    public List<SysAuditLog> getLogList() {
        LambdaQueryWrapper<SysAuditLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(SysAuditLog::getCreateTime);
        wrapper.last("LIMIT 500");
        return baseMapper.selectList(wrapper);
    }
}

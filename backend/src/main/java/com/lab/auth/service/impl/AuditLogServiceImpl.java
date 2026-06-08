package com.lab.auth.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lab.auth.entity.AuditLog;
import com.lab.auth.mapper.AuditLogMapper;
import com.lab.auth.service.AuditLogService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AuditLogServiceImpl extends ServiceImpl<AuditLogMapper, AuditLog> implements AuditLogService {

    @Override
    public void log(String username, String operation, String target, String detail, String ip) {
        AuditLog auditLog = new AuditLog();
        auditLog.setUsername(username);
        auditLog.setOperation(operation);
        auditLog.setTarget(target);
        auditLog.setDetail(detail);
        auditLog.setIp(ip);
        auditLog.setCreateTime(LocalDateTime.now());
        baseMapper.insert(auditLog);
    }

    @Override
    public List<AuditLog> getAuditLogList() {
        return baseMapper.selectList(null);
    }
}

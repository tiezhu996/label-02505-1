package com.lab.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lab.auth.entity.SysAuditLog;
import java.util.List;

public interface AuditLogService extends IService<SysAuditLog> {

    void log(Long userId, String username, String action, String targetType, String targetId, String detail, String ipAddress);

    List<SysAuditLog> getLogList();
}

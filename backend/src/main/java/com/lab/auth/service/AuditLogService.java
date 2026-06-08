package com.lab.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lab.auth.entity.AuditLog;

import java.util.List;

public interface AuditLogService extends IService<AuditLog> {

    void log(String username, String operation, String target, String detail, String ip);

    List<AuditLog> getAuditLogList();
}

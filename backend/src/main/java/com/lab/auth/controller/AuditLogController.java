package com.lab.auth.controller;

import com.lab.auth.entity.AuditLog;
import com.lab.auth.service.AuditLogService;
import com.lab.auth.util.Result;
import org.apache.shiro.authz.annotation.RequiresAuthentication;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/audit")
@RequiresAuthentication
public class AuditLogController {

    @Autowired
    private AuditLogService auditLogService;

    @GetMapping("/list")
    @RequiresPermissions("audit:view")
    public Result<List<AuditLog>> getAuditLogList() {
        List<AuditLog> logs = auditLogService.getAuditLogList();
        return Result.success(logs);
    }
}

package com.lab.auth.controller;

import com.lab.auth.entity.SysAuditLog;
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
@RequestMapping("/api/log")
@RequiresAuthentication
public class AuditLogController {

    @Autowired
    private AuditLogService auditLogService;

    @GetMapping("/list")
    @RequiresPermissions("log:view")
    public Result<List<SysAuditLog>> getLogList() {
        List<SysAuditLog> logs = auditLogService.getLogList();
        return Result.success(logs);
    }
}

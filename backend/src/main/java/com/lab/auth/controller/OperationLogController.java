package com.lab.auth.controller;

import com.lab.auth.entity.SysOperationLog;
import com.lab.auth.service.OperationLogService;
import com.lab.auth.util.Result;
import org.apache.shiro.authz.annotation.RequiresAuthentication;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/log")
@RequiresAuthentication
public class OperationLogController {

    @Autowired
    private OperationLogService operationLogService;

    @GetMapping("/list")
    @RequiresPermissions("log:view")
    public Result<List<SysOperationLog>> getLogList() {
        List<SysOperationLog> logs = operationLogService.getLogList();
        return Result.success(logs);
    }
}

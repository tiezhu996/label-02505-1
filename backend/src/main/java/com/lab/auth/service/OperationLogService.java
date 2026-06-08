package com.lab.auth.service;

import com.lab.auth.entity.SysOperationLog;

import java.util.List;

public interface OperationLogService {

    /**
     * 记录操作日志
     */
    void record(String action, String target, String detail);

    /**
     * 获取操作日志列表（按时间倒序）
     */
    List<SysOperationLog> list();
}

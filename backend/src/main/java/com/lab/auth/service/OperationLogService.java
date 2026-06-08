package com.lab.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lab.auth.entity.SysOperationLog;
import java.util.List;

public interface OperationLogService extends IService<SysOperationLog> {

    List<SysOperationLog> getLogList();

    void saveLog(String username, String operation, String method, String params, String ip, Integer status, String errorMsg, Long costTime);
}

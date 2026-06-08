package com.lab.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lab.auth.entity.SysOperationLog;
import com.lab.auth.mapper.SysOperationLogMapper;
import com.lab.auth.service.OperationLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OperationLogServiceImpl extends ServiceImpl<SysOperationLogMapper, SysOperationLog> implements OperationLogService {

    @Autowired
    private SysOperationLogMapper operationLogMapper;

    @Override
    public List<SysOperationLog> getLogList() {
        QueryWrapper<SysOperationLog> wrapper = new QueryWrapper<>();
        wrapper.orderByDesc("create_time");
        return operationLogMapper.selectList(wrapper);
    }

    @Override
    public void saveLog(String username, String operation, String method, String params, String ip, Integer status, String errorMsg, Long costTime) {
        SysOperationLog log = new SysOperationLog();
        log.setUsername(username);
        log.setOperation(operation);
        log.setMethod(method);
        log.setParams(params);
        log.setIp(ip);
        log.setStatus(status);
        log.setErrorMsg(errorMsg);
        log.setCostTime(costTime);
        log.setCreateTime(LocalDateTime.now());
        operationLogMapper.insert(log);
    }
}

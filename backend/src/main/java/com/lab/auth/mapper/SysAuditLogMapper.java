package com.lab.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lab.auth.entity.SysAuditLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SysAuditLogMapper extends BaseMapper<SysAuditLog> {
}

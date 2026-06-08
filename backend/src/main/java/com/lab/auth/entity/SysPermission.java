package com.lab.auth.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
@TableName("sys_permission")
public class SysPermission {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String permName;

    private String permDesc;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}

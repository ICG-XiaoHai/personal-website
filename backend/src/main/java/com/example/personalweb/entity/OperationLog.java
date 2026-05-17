package com.example.personalweb.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 操作日志实体类
 * 对应数据库表 operation_log
 */
@Data
@TableName("operation_log")
public class OperationLog {

    // 主键ID
    @TableId(type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    // 操作管理员ID
    @Schema(description = "操作管理员ID")
    private Integer adminUserId;

    // 操作类型(如 DELETE_ARTICLE, UPDATE_MODULE)
    @Schema(description = "操作类型(如 DELETE_ARTICLE, UPDATE_MODULE)")
    private String operation;

    // 操作详情(JSON)
    @Schema(description = "操作详情(JSON)")
    private String detail;

    // 操作IP
    @Schema(description = "操作IP")
    private String ipAddress;

    // 创建时间
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
}

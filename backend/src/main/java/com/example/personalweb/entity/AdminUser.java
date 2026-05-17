package com.example.personalweb.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理员用户实体类
 * 对应数据库表 admin_user
 */
@Data
@TableName("admin_user")
public class AdminUser {

    // 主键ID
    @TableId(type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Integer id;

    // 用户名
    @Schema(description = "用户名")
    private String username;

    // 密码哈希值(bcrypt)
    @JsonIgnore
    @Schema(description = "密码哈希值(bcrypt)")
    private String passwordHash;

    // 头像URL
    @Schema(description = "头像URL")
    private String avatar;

    // 最后登录IP
    @Schema(description = "最后登录IP")
    private String lastLoginIp;

    // 最后登录时间
    @Schema(description = "最后登录时间")
    private LocalDateTime lastLoginTime;

    // 创建时间
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
}

package com.example.personalweb.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 留言消息实体类
 * 对应数据库表 contact_message
 */
@Data
@TableName("contact_message")
public class ContactMessage {

    // 主键ID
    @TableId(type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Integer id;

    // 联系人姓名
    @Schema(description = "联系人姓名")
    private String name;

    // 电子邮箱
    @Schema(description = "电子邮箱")
    private String email;

    // 留言内容
    @Schema(description = "留言内容")
    private String content;

    // 状态(0-待审核, 1-已通过, 2-已拒绝)
    @Schema(description = "状态(0-待审核, 1-已通过, 2-已拒绝)")
    private Integer status;

    // 回复内容
    @Schema(description = "回复内容")
    private String replyContent;

    // 回复时间
    @Schema(description = "回复时间")
    private LocalDateTime repliedAt;

    // 留言IP
    @Schema(description = "留言IP")
    private String ipAddress;

    // 创建时间
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
}

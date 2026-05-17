package com.example.personalweb.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("friend")
public class Friend {

    @TableId(type = IdType.AUTO)
    @Schema(description = "友链ID")
    private Integer id;

    @Schema(description = "友链名称")
    private String name;

    @Schema(description = "链接地址")
    private String url;

    @Schema(description = "头像URL")
    private String avatar;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "排序")
    private Integer sortOrder;

    @Schema(description = "是否启用(0-禁用, 1-启用)")
    private Integer enabled;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;
}
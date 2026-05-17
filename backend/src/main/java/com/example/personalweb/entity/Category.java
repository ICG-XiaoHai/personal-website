package com.example.personalweb.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 文章分类实体类
 * 对应数据库表 category
 */
@Data
@TableName("category")
public class Category {

    // 主键ID
    @TableId(type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Integer id;

    // 分类名称
    @Schema(description = "分类名称")
    private String name;

    // URL友好别名
    @Schema(description = "URL友好别名")
    private String slug;

    // 排序
    @Schema(description = "排序")
    private Integer sortOrder;

    // 创建时间
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
}

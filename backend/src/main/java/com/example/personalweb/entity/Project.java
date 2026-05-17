package com.example.personalweb.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 作品项目实体类
 * 对应数据库表 project
 */
@Data
@TableName("project")
public class Project {

    // 主键ID
    @TableId(type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Integer id;

    // 项目名称
    @Schema(description = "项目名称")
    private String name;

    // 封面图片URL
    @Schema(description = "封面图片URL")
    private String coverImage;

    // 项目描述
    @Schema(description = "项目描述")
    private String description;

    // 技术栈(逗号分隔)
    @Schema(description = "技术栈(逗号分隔)")
    private String techStack;

    // 项目演示链接
    @Schema(description = "项目演示链接")
    private String projectUrl;

    // 源码链接(GitHub等)
    @Schema(description = "源码链接(GitHub等)")
    private String sourceUrl;

    // 排序权重(越大越靠前)
    @Schema(description = "排序权重(越大越靠前)")
    private Integer sortWeight;

    // 是否启用(0-禁用, 1-启用)
    @Schema(description = "是否启用(0-禁用, 1-启用)")
    private Integer enabled;

    // 创建时间
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    // 更新时间
    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;
}

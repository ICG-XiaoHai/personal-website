package com.example.personalweb.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 文章实体类
 * 对应数据库表 article
 */
@Data
@TableName("article")
public class Article {

    // 主键ID
    @TableId(type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Integer id;

    // 文章标题
    @Schema(description = "文章标题")
    private String title;

    // 文章摘要
    @Schema(description = "文章摘要")
    private String summary;

    // 文章内容(Markdown格式)
    @Schema(description = "文章内容(Markdown格式)")
    private String content;

    // 封面图片URL
    @Schema(description = "封面图片URL")
    private String coverImage;

    // 状态(0-草稿, 1-已发布)
    @Schema(description = "状态(0-草稿, 1-已发布)")
    private Integer status;

    // 分类ID
    @Schema(description = "分类ID")
    private Integer categoryId;

    // 标签(逗号分隔)
    @Schema(description = "标签(逗号分隔)")
    private String tags;

    // 浏览次数
    @Schema(description = "浏览次数")
    private Integer viewCount;

    // 是否置顶(0-否, 1-是)
    @Schema(description = "是否置顶(0-否, 1-是)")
    private Integer isTop;

    // 发布时间
    @Schema(description = "发布时间")
    private LocalDateTime publishedAt;

    // 创建时间
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    // 更新时间
    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;
}

package com.example.personalweb.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 文章视图对象
 */
@Data
public class ArticleVO {
    
    // 文章ID
    @Schema(description = "文章ID", required = true)
    private Integer id;
    
    // 文章标题
    @Schema(description = "文章标题", required = true)
    private String title;
    
    // 文章摘要
    @Schema(description = "文章摘要")
    private String summary;
    
    // 文章内容(Markdown)
    @Schema(description = "文章内容(Markdown)")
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
    
    // 分类名称
    @Schema(description = "分类名称")
    private String categoryName;
    
    // 标签列表
    @Schema(description = "标签列表")
    private List<String> tags;
    
    // 浏览次数
    @Schema(description = "浏览次数")
    private Integer viewCount;
    
    // 是否置顶
    @Schema(description = "是否置顶")
    private Boolean isTop;
    
    // 发布时间
    @Schema(description = "发布时间")
    private LocalDateTime publishedAt;
    
    // 创建时间
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
    
    // 更新时间
    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;
    
    // 上一篇文章
    @Schema(description = "上一篇文章")
    private ArticleNavVO prevArticle;
    
    // 下一篇文章
    @Schema(description = "下一篇文章")
    private ArticleNavVO nextArticle;

    /**
     * 文章导航视图对象(上一篇/下一篇)
     */
    @Data
    public static class ArticleNavVO {
        
        // 文章ID
        @Schema(description = "文章ID", required = true)
        private Integer id;
        
        // 文章标题
        @Schema(description = "文章标题", required = true)
        private String title;
    }
}

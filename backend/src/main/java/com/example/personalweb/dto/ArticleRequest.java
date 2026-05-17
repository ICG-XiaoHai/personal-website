package com.example.personalweb.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 文章创建/更新请求
 */
@Data
public class ArticleRequest {
    
    // 文章标题
    @NotBlank(message = "文章标题不能为空")
    @Size(max = 200)
    @Schema(description = "文章标题", required = true)
    private String title;

    // 文章摘要
    @Size(max = 500)
    @Schema(description = "文章摘要")
    private String summary;

    // 文章内容(Markdown)
    @NotBlank(message = "文章内容不能为空")
    @Schema(description = "文章内容(Markdown)", required = true)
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
    
    // 是否置顶
    @Schema(description = "是否置顶")
    private Boolean isTop;
}

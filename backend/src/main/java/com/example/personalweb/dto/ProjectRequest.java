package com.example.personalweb.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 项目创建/更新请求
 */
@Data
public class ProjectRequest {
    
    // 项目名称
    @NotBlank(message = "项目名称不能为空")
    @Size(max = 100)
    @Schema(description = "项目名称", required = true)
    private String name;

    // 封面图片URL
    @Schema(description = "封面图片URL")
    private String coverImage;
    
    // 项目描述
    @Schema(description = "项目描述")
    private String description;
    
    // 技术栈
    @Schema(description = "技术栈")
    private String techStack;
    
    // 项目链接
    @Schema(description = "项目链接")
    private String projectUrl;
    
    // 源代码链接
    @Schema(description = "源代码链接")
    private String sourceUrl;
    
    // 排序权重
    @Schema(description = "排序权重")
    private Integer sortWeight;
    
    // 是否启用
    @Schema(description = "是否启用")
    private Boolean enabled;
}

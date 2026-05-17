package com.example.personalweb.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 分类创建/更新请求
 */
@Data
public class CategoryRequest {
    
    // 分类名称
    @NotBlank(message = "分类名称不能为空")
    @Size(max = 50)
    @Schema(description = "分类名称", required = true)
    private String name;

    // 分类别名
    @NotBlank(message = "分类别名不能为空")
    @Size(max = 50)
    @Schema(description = "分类别名", required = true)
    private String slug;

    // 排序顺序
    @Schema(description = "排序顺序")
    private Integer sortOrder;
}

package com.example.personalweb.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 模块配置更新请求
 */
@Data
public class ModuleUpdateRequest {
    
    // 是否启用
    @Schema(description = "是否启用")
    private Boolean enabled;
    
    // 排序顺序
    @Schema(description = "排序顺序")
    private Integer sortOrder;
    
    // 模块标题
    @Schema(description = "模块标题")
    private String title;
    
    // 额外配置(JSON对象，前端直接传)
    @Schema(description = "额外配置(JSON对象)")
    private Object extraConfig;
}

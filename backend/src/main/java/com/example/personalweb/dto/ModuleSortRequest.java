package com.example.personalweb.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/**
 * 模块排序请求
 */
@Data
public class ModuleSortRequest {
    
    // 排序列表
    @NotEmpty(message = "排序列表不能为空")
    @Schema(description = "排序列表", required = true)
    private List<SortItem> orders;

    /**
     * 排序项
     */
    @Data
    public static class SortItem {
        
        // 模块标识
        @Schema(description = "模块标识", required = true)
        private String moduleKey;
        
        // 排序顺序
        @Schema(description = "排序顺序", required = true)
        private Integer sortOrder;
    }
}

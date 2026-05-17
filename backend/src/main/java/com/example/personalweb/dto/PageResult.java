package com.example.personalweb.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 分页结果封装
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> {
    
    // 当前页记录列表
    @Schema(description = "当前页记录列表", required = true)
    private List<T> records;
    
    // 总记录数
    @Schema(description = "总记录数", required = true)
    private long total;
    
    // 当前页码
    @Schema(description = "当前页码", required = true)
    private long page;
    
    // 每页记录数
    @Schema(description = "每页记录数", required = true)
    private long size;
    
    // 总页数
    @Schema(description = "总页数", required = true)
    private long pages;
}

package com.example.personalweb.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Map;

/**
 * 站点配置更新请求
 */
@Data
public class SiteConfigRequest {
    
    // 配置键值对
    @Schema(description = "配置键值对", required = true)
    private Map<String, String> configs;
}

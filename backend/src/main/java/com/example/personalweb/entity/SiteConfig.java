package com.example.personalweb.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 站点配置实体类
 * 对应数据库表 site_config
 */
@Data
@TableName("site_config")
public class SiteConfig {

    // 配置键(主键)
    @TableId("config_key")
    @Schema(description = "配置键(主键)")
    private String configKey;

    // 配置值
    @Schema(description = "配置值")
    private String configValue;

    // 配置说明
    @Schema(description = "配置说明")
    private String description;

    // 最后更新时间
    @Schema(description = "最后更新时间")
    private LocalDateTime updatedAt;
}

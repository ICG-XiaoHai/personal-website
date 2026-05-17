package com.example.personalweb.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 前台模块配置实体类
 * 对应数据库表 frontend_module_config
 */
@Data
@TableName("frontend_module_config")
public class FrontendModuleConfig {

    // 主键ID
    @TableId(type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Integer id;

    // 模块唯一标识(如 show_about, show_blog, show_music_player)
    @Schema(description = "模块唯一标识(如 show_about, show_blog, show_music_player)")
    private String moduleKey;

    // 是否启用(0-禁用, 1-启用)
    @Schema(description = "是否启用(0-禁用, 1-启用)")
    private Integer enabled;

    // 前台显示排序(数值越小越靠前)
    @Schema(description = "前台显示排序(数值越小越靠前)")
    private Integer sortOrder;

    // 模块自定义标题
    @Schema(description = "模块自定义标题")
    private String title;

    // 扩展配置(JSON格式)
    @Schema(description = "扩展配置(JSON格式)")
    private String extraConfig;

    // 最后更新时间
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @Schema(description = "最后更新时间")
    private LocalDateTime updatedAt;
}

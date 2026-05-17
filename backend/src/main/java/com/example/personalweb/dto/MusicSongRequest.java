package com.example.personalweb.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 歌曲创建/更新请求
 */
@Data
public class MusicSongRequest {
    
    // 歌曲名称
    @NotBlank(message = "歌曲名不能为空")
    @Size(max = 100)
    @Schema(description = "歌曲名称", required = true)
    private String title;

    // 艺术家
    @Size(max = 100)
    @Schema(description = "艺术家")
    private String artist;

    // 封面图片URL
    @Schema(description = "封面图片URL")
    private String coverUrl;

    // 音频文件URL
    @NotBlank(message = "音频URL不能为空")
    @Size(max = 255)
    @Schema(description = "音频文件URL", required = true)
    private String audioUrl;

    // LRC歌词内容
    @Schema(description = "LRC歌词内容")
    private String lrcContent;
    
    // 时长(秒)
    @Schema(description = "时长(秒)")
    private Integer duration;
    
    // 排序顺序
    @Schema(description = "排序顺序")
    private Integer sortOrder;
    
    // 是否启用
    @Schema(description = "是否启用")
    private Boolean enabled;
}

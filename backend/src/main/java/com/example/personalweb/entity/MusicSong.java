package com.example.personalweb.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 音乐歌曲实体类
 * 对应数据库表 music_song
 */
@Data
@TableName("music_song")
public class MusicSong {

    // 主键ID
    @TableId(type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Integer id;

    // 歌曲名
    @Schema(description = "歌曲名")
    private String title;

    // 艺术家
    @Schema(description = "艺术家")
    private String artist;

    // 专辑封面URL
    @Schema(description = "专辑封面URL")
    private String coverUrl;

    // 音频文件URL(本地路径或外链)
    @Schema(description = "音频文件URL(本地路径或外链)")
    private String audioUrl;

    // LRC格式歌词文本
    @Schema(description = "LRC格式歌词文本")
    private String lrcContent;

    // 时长(秒)
    @Schema(description = "时长(秒)")
    private Integer duration;

    // 播放列表排序
    @Schema(description = "播放列表排序")
    private Integer sortOrder;

    // 是否启用(0-禁用, 1-启用)
    @Schema(description = "是否启用(0-禁用, 1-启用)")
    private Integer enabled;

    // 创建时间
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    // 更新时间
    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;
}

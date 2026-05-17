package com.example.personalweb.controller.front;

import com.example.personalweb.dto.Result;
import com.example.personalweb.service.MusicSongService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 前台音乐控制器
 * 提供前台音乐播放列表
 */
@Slf4j
@RestController
@RequestMapping("/api/front/music")
@RequiredArgsConstructor
@Tag(name = "前台音乐")
public class FrontMusicController {

    private final MusicSongService musicSongService;

    @GetMapping("/playlist")
    @Operation(summary = "获取公开播放列表")
    public Result<?> playlist() {
        log.info("获取前台音乐播放列表");
        return Result.success(musicSongService.getPublicPlaylist());
    }
}

package com.example.personalweb.controller.admin;

import com.example.personalweb.dto.MusicSongRequest;
import com.example.personalweb.dto.Result;
import com.example.personalweb.entity.MusicSong;
import com.example.personalweb.service.MusicSongService;
import com.example.personalweb.utils.LogUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 音乐管理控制器
 * 管理音乐歌曲的增删改查操作
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/music/songs")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "音乐管理")
public class AdminMusicController {

    private final MusicSongService musicSongService;

    @GetMapping
    @Operation(summary = "分页查询歌曲列表")
    public Result<?> list(
            @RequestParam(defaultValue = "1") @Parameter(description = "页码") int page,
            @RequestParam(defaultValue = "10") @Parameter(description = "每页条数") int size) {
        log.info("分页查询歌曲列表: page={}, size={}", page, size);
        return Result.success(musicSongService.getAdminList(page, size));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取歌曲详情")
    public Result<?> detail(@PathVariable @Parameter(description = "歌曲ID") Integer id) {
        log.info("获取歌曲详情: id={}", id);
        return Result.success(musicSongService.getById(id));
    }

    @PostMapping
    @Operation(summary = "创建歌曲")
    public Result<?> create(@Valid @RequestBody MusicSongRequest req) {
        log.info("创建歌曲: title={}, artist={}", req.getTitle(), req.getArtist());
        return Result.success("歌曲添加成功", musicSongService.create(req));
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新歌曲")
    public Result<?> update(@PathVariable @Parameter(description = "歌曲ID") Integer id,
                            @RequestBody MusicSongRequest req) {
        log.info("更新歌曲: id={}, title={}", id, req.getTitle());
        musicSongService.update(id, req);
        return Result.success("歌曲更新成功", null);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除歌曲（含数据库记录与磁盘文件）")
    public Result<?> delete(@PathVariable @Parameter(description = "歌曲ID") Integer id,
                            HttpServletRequest request) {
        log.info("删除歌曲请求: id={}", id);

        MusicSong song = musicSongService.getById(id);

        Map<String, Object> deleteResult = musicSongService.delete(id);

        ObjectMapper mapper = new ObjectMapper();
        ObjectNode logDetail = mapper.createObjectNode();
        logDetail.put("musicId", id);
        logDetail.put("title", song.getTitle());
        logDetail.put("artist", song.getArtist() != null ? song.getArtist() : "");
        logDetail.put("audioFile", song.getAudioUrl() != null ? song.getAudioUrl() : "");
        logDetail.put("coverFile", song.getCoverUrl() != null ? song.getCoverUrl() : "");
        LogUtils.record("DELETE_MUSIC", logDetail.toString(), request);

        return Result.success("歌曲删除成功", deleteResult);
    }
}

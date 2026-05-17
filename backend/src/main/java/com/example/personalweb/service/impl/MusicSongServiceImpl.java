package com.example.personalweb.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.personalweb.dto.MusicSongRequest;
import com.example.personalweb.dto.PageResult;
import com.example.personalweb.entity.MusicSong;
import com.example.personalweb.exception.BusinessException;
import com.example.personalweb.mapper.MusicSongMapper;
import com.example.personalweb.service.FileService;
import com.example.personalweb.service.MusicSongService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 音乐歌曲服务实现类
 * <p>
 * 实现歌曲的增删改查操作，支持前台已启用歌曲的播放列表查询
 * 以及后台完整的歌曲管理功能。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MusicSongServiceImpl implements MusicSongService {

    private final MusicSongMapper musicSongMapper;
    private final FileService fileService;

    @Override
    public List<MusicSong> getPublicPlaylist() {
        log.info("获取公开歌曲播放列表");
        List<MusicSong> songs = musicSongMapper.selectList(
                new LambdaQueryWrapper<MusicSong>()
                        .eq(MusicSong::getEnabled, 1)
                        .orderByAsc(MusicSong::getSortOrder));
        log.info("获取公开歌曲播放列表成功: 返回{}首歌曲", songs.size());
        return songs;
    }

    @Override
    public PageResult<MusicSong> getAdminList(int page, int size) {
        log.info("分页查询歌曲列表: page={}, size={}", page, size);
        Page<MusicSong> pageResult = musicSongMapper.selectPage(
                new Page<>(page, size),
                new LambdaQueryWrapper<MusicSong>().orderByAsc(MusicSong::getSortOrder));

        PageResult<MusicSong> result = new PageResult<>();
        result.setRecords(pageResult.getRecords());
        result.setTotal(pageResult.getTotal());
        result.setPage(pageResult.getCurrent());
        result.setSize(pageResult.getSize());
        result.setPages(pageResult.getPages());
        log.info("分页查询歌曲列表成功: 返回{}条, 总{}条", result.getRecords().size(), result.getTotal());
        return result;
    }

    @Override
    public MusicSong getById(Integer id) {
        log.info("获取歌曲详情: id={}", id);
        MusicSong song = musicSongMapper.selectById(id);
        if (song == null) {
            log.warn("获取歌曲详情失败 - 歌曲不存在: id={}", id);
            throw new BusinessException(404, "歌曲不存在");
        }
        log.info("获取歌曲详情成功: id={}, title={}", id, song.getTitle());
        return song;
    }

    @Override
    @Transactional
    public Integer create(MusicSongRequest req) {
        log.info("创建歌曲: title={}, artist={}", req.getTitle(), req.getArtist());
        MusicSong song = new MusicSong();
        song.setTitle(req.getTitle());
        song.setArtist(req.getArtist());
        song.setCoverUrl(req.getCoverUrl());
        song.setAudioUrl(req.getAudioUrl());
        song.setLrcContent(req.getLrcContent());
        song.setDuration(req.getDuration());
        song.setSortOrder(req.getSortOrder() != null ? req.getSortOrder() : 0);
        song.setEnabled(req.getEnabled() != null && req.getEnabled() ? 1 : 1);
        musicSongMapper.insert(song);
        log.info("创建歌曲成功: id={}, title={}", song.getId(), req.getTitle());
        return song.getId();
    }

    @Override
    @Transactional
    public void update(Integer id, MusicSongRequest req) {
        log.info("更新歌曲: id={}, title={}", id, req.getTitle());
        MusicSong song = musicSongMapper.selectById(id);
        if (song == null) {
            log.warn("更新歌曲失败 - 歌曲不存在: id={}", id);
            throw new BusinessException(404, "歌曲不存在");
        }
        if (req.getTitle() != null) song.setTitle(req.getTitle());
        if (req.getArtist() != null) song.setArtist(req.getArtist());
        if (req.getCoverUrl() != null) song.setCoverUrl(req.getCoverUrl());
        if (req.getAudioUrl() != null) song.setAudioUrl(req.getAudioUrl());
        if (req.getLrcContent() != null) song.setLrcContent(req.getLrcContent());
        if (req.getDuration() != null) song.setDuration(req.getDuration());
        if (req.getSortOrder() != null) song.setSortOrder(req.getSortOrder());
        if (req.getEnabled() != null) song.setEnabled(req.getEnabled() ? 1 : 0);
        musicSongMapper.updateById(song);
        log.info("更新歌曲成功: id={}", id);
    }

    @Override
    @Transactional
    public Map<String, Object> delete(Integer id) {
        log.info("删除歌曲: id={}", id);

        MusicSong song = musicSongMapper.selectById(id);
        if (song == null) {
            log.warn("删除歌曲失败 - 歌曲不存在: id={}", id);
            throw new BusinessException(404, "歌曲不存在");
        }

        String coverUrl = song.getCoverUrl();
        String audioUrl = song.getAudioUrl();

        musicSongMapper.deleteById(id);
        log.info("数据库记录删除成功: id={}, title={}", id, song.getTitle());

        List<String> deletedFiles = new ArrayList<>();
        List<String> missingFiles = new ArrayList<>();

        if (coverUrl != null && !coverUrl.isBlank()) {
            if (fileService.deleteFile(coverUrl)) {
                deletedFiles.add(coverUrl);
            } else {
                missingFiles.add(coverUrl);
            }
        }

        if (audioUrl != null && !audioUrl.isBlank()) {
            if (fileService.deleteFile(audioUrl)) {
                deletedFiles.add(audioUrl);
            } else {
                missingFiles.add(audioUrl);
            }
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", id);
        result.put("title", song.getTitle());
        result.put("artist", song.getArtist());
        result.put("deletedFiles", deletedFiles);
        result.put("missingFiles", missingFiles);
        log.info("歌曲删除完成: id={}, title={}, deletedFiles={}, missingFiles={}",
                id, song.getTitle(), deletedFiles.size(), missingFiles.size());
        return result;
    }
}

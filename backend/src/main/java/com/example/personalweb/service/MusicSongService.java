package com.example.personalweb.service;

import com.example.personalweb.dto.MusicSongRequest;
import com.example.personalweb.dto.PageResult;
import com.example.personalweb.entity.MusicSong;
import java.util.List;
import java.util.Map;

/**
 * 音乐歌曲服务接口
 * <p>
 * 提供歌曲的增删改查操作，支持前台播放列表查询（仅已启用歌曲）
 * 以及后台完整的歌曲管理功能。
 */
public interface MusicSongService {

    /**
     * 获取公开的歌曲播放列表（前台展示，仅已启用）
     *
     * @return 歌曲实体列表
     */
    List<MusicSong> getPublicPlaylist();

    /**
     * 获取所有歌曲列表（后台管理，分页）
     *
     * @param page 页码
     * @param size 每页条数
     * @return 歌曲分页数据
     */
    PageResult<MusicSong> getAdminList(int page, int size);

    /**
     * 根据ID获取歌曲详情
     *
     * @param id 歌曲ID
     * @return 歌曲实体
     */
    MusicSong getById(Integer id);

    /**
     * 创建新歌曲
     *
     * @param req 歌曲创建请求
     * @return 新歌曲ID
     */
    Integer create(MusicSongRequest req);

    /**
     * 更新歌曲信息
     *
     * @param id  歌曲ID
     * @param req 歌曲更新请求
     */
    void update(Integer id, MusicSongRequest req);

    /**
     * 删除歌曲（含数据库记录和磁盘文件）
     * <p>
     * 删除数据库记录后同步清理对应的封面图片和音频文件。
     * 返回删除结果详情，包含已删除文件路径和未找到的文件列表。
     *
     * @param id 歌曲ID
     * @return 删除结果（id, title, artist, deletedFiles, missingFiles）
     */
    Map<String, Object> delete(Integer id);
}

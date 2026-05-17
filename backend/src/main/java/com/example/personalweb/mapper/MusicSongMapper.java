package com.example.personalweb.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.personalweb.entity.MusicSong;
import org.apache.ibatis.annotations.Mapper;

/**
 * 音乐歌曲数据访问层
 * 提供歌曲表的数据库操作，包含歌曲信息和LRC歌词
 */
@Mapper
public interface MusicSongMapper extends BaseMapper<MusicSong> {
}

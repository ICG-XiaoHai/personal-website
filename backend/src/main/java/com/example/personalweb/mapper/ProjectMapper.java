package com.example.personalweb.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.personalweb.entity.Project;
import org.apache.ibatis.annotations.Mapper;

/**
 * 项目/作品数据访问层
 * 提供项目表的数据库操作
 */
@Mapper
public interface ProjectMapper extends BaseMapper<Project> {
}

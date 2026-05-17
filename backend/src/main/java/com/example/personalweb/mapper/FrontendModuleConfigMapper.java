package com.example.personalweb.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.personalweb.entity.FrontendModuleConfig;
import org.apache.ibatis.annotations.Mapper;

/**
 * 前台模块配置数据访问层
 * 提供前台模块配置表的数据库操作，控制前台各模块的启用/禁用和排序
 */
@Mapper
public interface FrontendModuleConfigMapper extends BaseMapper<FrontendModuleConfig> {
}

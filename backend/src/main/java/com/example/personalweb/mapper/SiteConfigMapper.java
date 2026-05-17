package com.example.personalweb.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.personalweb.entity.SiteConfig;
import org.apache.ibatis.annotations.Mapper;

/**
 * 站点配置数据访问层
 * 提供站点配置表的数据库操作，以键值对形式存储站点全局设置
 */
@Mapper
public interface SiteConfigMapper extends BaseMapper<SiteConfig> {
}

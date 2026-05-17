package com.example.personalweb.service;

import java.util.Map;

/**
 * 站点配置服务接口
 * <p>
 * 提供站点全局配置的查询与更新功能，
 * 以键值对（key-value）形式管理站点基础信息。
 */
public interface SiteConfigService {

    /**
     * 获取公开的站点配置（前台展示）
     *
     * @return 配置键值对映射
     */
    Map<String, String> getPublicConfig();

    /**
     * 获取全部站点配置（后台管理）
     *
     * @return 配置键值对映射
     */
    Map<String, String> getAllConfig();

    /**
     * 批量更新站点配置
     *
     * @param configs 待更新的配置键值对映射
     */
    void update(Map<String, String> configs);
}

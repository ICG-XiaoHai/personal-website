package com.example.personalweb.service.impl;

import com.example.personalweb.entity.SiteConfig;
import com.example.personalweb.mapper.SiteConfigMapper;
import com.example.personalweb.service.SiteConfigService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 站点配置服务实现类
 * <p>
 * 实现站点全局配置的查询与更新功能，
 * 以键值对（key-value）形式管理站点基础信息。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SiteConfigServiceImpl implements SiteConfigService {

    private final SiteConfigMapper siteConfigMapper;

    @Override
    public Map<String, String> getPublicConfig() {
        log.info("获取公开站点配置");
        Map<String, String> config = getAllConfig();
        log.info("获取公开站点配置成功: 返回{}个配置项", config.size());
        return config;
    }

    @Override
    public Map<String, String> getAllConfig() {
        log.info("获取全部站点配置");
        List<SiteConfig> list = siteConfigMapper.selectList(null);
        Map<String, String> result = new LinkedHashMap<>();
        for (SiteConfig sc : list) {
            result.put(sc.getConfigKey(), sc.getConfigValue());
        }
        log.info("获取全部站点配置成功: 返回{}个配置项", result.size());
        return result;
    }

    @Override
    @Transactional
    public void update(Map<String, String> configs) {
        log.info("批量更新站点配置: 涉及{}个配置项", configs.size());
        for (Map.Entry<String, String> entry : configs.entrySet()) {
            SiteConfig sc = siteConfigMapper.selectById(entry.getKey());
            if (sc != null) {
                sc.setConfigValue(entry.getValue());
                siteConfigMapper.updateById(sc);
            } else {
                log.warn("批量更新站点配置 - 配置项不存在: key={}", entry.getKey());
            }
        }
        log.info("批量更新站点配置成功");
    }
}

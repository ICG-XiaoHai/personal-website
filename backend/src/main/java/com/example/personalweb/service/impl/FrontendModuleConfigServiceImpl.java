package com.example.personalweb.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.personalweb.dto.ModuleUpdateRequest;
import com.example.personalweb.dto.ModuleSortRequest;
import com.example.personalweb.entity.FrontendModuleConfig;
import com.example.personalweb.exception.BusinessException;
import com.example.personalweb.mapper.FrontendModuleConfigMapper;
import com.example.personalweb.service.FrontendModuleConfigService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 前台模块配置服务实现类
 * <p>
 * 实现前台模块的动态配置管理，支持模块的启用/禁用、
 * 排序调整及额外配置（JSON）更新。
 * 前台仅获取已启用且按排序顺序排列的模块列表。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FrontendModuleConfigServiceImpl implements FrontendModuleConfigService {

    private final FrontendModuleConfigMapper moduleMapper;
    private final ObjectMapper objectMapper;

    @Override
    public List<FrontendModuleConfig> getEnabledList() {
        log.info("获取已启用的前台模块列表");
        List<FrontendModuleConfig> modules = moduleMapper.selectList(
                new LambdaQueryWrapper<FrontendModuleConfig>()
                        .eq(FrontendModuleConfig::getEnabled, 1)
                        .orderByAsc(FrontendModuleConfig::getSortOrder));
        log.info("获取已启用的前台模块列表成功: 返回{}个模块", modules.size());
        return modules;
    }

    @Override
    public List<FrontendModuleConfig> getAllList() {
        log.info("获取所有前台模块列表（管理端）");
        List<FrontendModuleConfig> modules = moduleMapper.selectList(
                new LambdaQueryWrapper<FrontendModuleConfig>()
                        .orderByAsc(FrontendModuleConfig::getSortOrder));
        log.info("获取所有前台模块列表成功: 返回{}个模块", modules.size());
        return modules;
    }

    @Override
    @Transactional
    public void update(String moduleKey, ModuleUpdateRequest req) {
        log.info("更新模块配置: moduleKey={}, enabled={}", moduleKey, req.getEnabled());
        FrontendModuleConfig module = moduleMapper.selectOne(
                new LambdaQueryWrapper<FrontendModuleConfig>()
                        .eq(FrontendModuleConfig::getModuleKey, moduleKey));
        if (module == null) {
            log.warn("更新模块配置失败 - 模块配置不存在: moduleKey={}", moduleKey);
            throw new BusinessException(404, "模块配置不存在");
        }
        if (req.getEnabled() != null) module.setEnabled(req.getEnabled() ? 1 : 0);
        if (req.getSortOrder() != null) module.setSortOrder(req.getSortOrder());
        if (req.getTitle() != null) module.setTitle(req.getTitle());
        if (req.getExtraConfig() != null) {
            if (req.getExtraConfig() instanceof String) {
                module.setExtraConfig((String) req.getExtraConfig());
            } else {
                try {
                    module.setExtraConfig(objectMapper.writeValueAsString(req.getExtraConfig()));
                } catch (JsonProcessingException e) {
                    throw new BusinessException(500, "额外配置JSON序列化失败");
                }
            }
        }
        moduleMapper.updateById(module);
        log.info("更新模块配置成功: moduleKey={}", moduleKey);
    }

    @Override
    @Transactional
    public void updateSort(ModuleSortRequest req) {
        log.info("批量更新模块排序: 涉及{}个模块", req.getOrders().size());
        for (ModuleSortRequest.SortItem item : req.getOrders()) {
            FrontendModuleConfig module = moduleMapper.selectOne(
                    new LambdaQueryWrapper<FrontendModuleConfig>()
                            .eq(FrontendModuleConfig::getModuleKey, item.getModuleKey()));
            if (module != null) {
                module.setSortOrder(item.getSortOrder());
                moduleMapper.updateById(module);
            } else {
                log.warn("批量更新模块排序 - 模块不存在: moduleKey={}", item.getModuleKey());
            }
        }
        log.info("批量更新模块排序成功");
    }
}

package com.example.personalweb.service;

import com.example.personalweb.dto.ModuleUpdateRequest;
import com.example.personalweb.dto.ModuleSortRequest;
import com.example.personalweb.entity.FrontendModuleConfig;
import java.util.List;

/**
 * 前台模块配置服务接口
 * <p>
 * 提供前台模块的动态配置管理，支持模块的启用/禁用、
 * 排序调整及额外配置（JSON）更新。
 */
public interface FrontendModuleConfigService {

    /**
     * 获取已启用的前台模块列表（按排序顺序）
     *
     * @return 已启用的模块配置列表
     */
    List<FrontendModuleConfig> getEnabledList();

    /**
     * 获取所有前台模块列表（后台管理，含禁用）
     *
     * @return 全部模块配置列表
     */
    List<FrontendModuleConfig> getAllList();

    /**
     * 更新单个模块配置
     *
     * @param moduleKey 模块唯一标识
     * @param req       模块更新请求
     */
    void update(String moduleKey, ModuleUpdateRequest req);

    /**
     * 批量更新模块排序
     *
     * @param req 排序请求（包含模块键值及新排序号）
     */
    void updateSort(ModuleSortRequest req);
}

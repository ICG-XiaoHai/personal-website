package com.example.personalweb.controller.admin;

import com.example.personalweb.dto.Result;
import com.example.personalweb.dto.SiteConfigRequest;
import com.example.personalweb.service.SiteConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 站点设置控制器
 * 管理站点基础配置
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/site-config")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "站点设置")
public class AdminSiteConfigController {

    private final SiteConfigService siteConfigService;

    @GetMapping
    @Operation(summary = "获取站点配置列表")
    public Result<?> getAll() {
        log.info("获取站点配置列表");
        return Result.success(siteConfigService.getAllConfig());
    }

    @PutMapping
    @Operation(summary = "批量更新站点配置")
    public Result<?> update(@RequestBody SiteConfigRequest req) {
        log.info("批量更新站点配置");
        if (req.getConfigs() != null) {
            siteConfigService.update(req.getConfigs());
        }
        return Result.success("配置更新成功", null);
    }
}

package com.example.personalweb.controller.front;

import com.example.personalweb.dto.Result;
import com.example.personalweb.service.SiteConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 前台站点配置控制器
 * 提供前台站点基本信息
 */
@Slf4j
@RestController
@RequestMapping("/api/front/site-config")
@RequiredArgsConstructor
@Tag(name = "前台站点配置")
public class FrontSiteConfigController {

    private final SiteConfigService siteConfigService;

    @GetMapping
    @Operation(summary = "获取前台站点配置")
    public Result<?> getConfig() {
        log.info("获取前台站点配置");
        return Result.success(siteConfigService.getPublicConfig());
    }
}

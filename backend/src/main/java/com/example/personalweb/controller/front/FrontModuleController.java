package com.example.personalweb.controller.front;

import com.example.personalweb.dto.Result;
import com.example.personalweb.service.FrontendModuleConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 前台模块控制器
 * 获取前台启用的模块列表
 */
@Slf4j
@RestController
@RequestMapping("/api/front/modules")
@RequiredArgsConstructor
@Tag(name = "前台模块")
public class FrontModuleController {

    private final FrontendModuleConfigService moduleService;

    @GetMapping
    @Operation(summary = "获取前台启用的模块列表")
    public Result<?> getEnabledModules() {
        log.info("获取前台启用的模块列表");
        return Result.success(moduleService.getEnabledList());
    }
}

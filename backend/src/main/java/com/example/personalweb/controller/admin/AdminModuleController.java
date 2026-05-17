package com.example.personalweb.controller.admin;

import com.example.personalweb.dto.ModuleSortRequest;
import com.example.personalweb.dto.ModuleUpdateRequest;
import com.example.personalweb.dto.Result;
import com.example.personalweb.service.FrontendModuleConfigService;
import com.example.personalweb.utils.LogUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 模块配置控制器
 * 管理前台模块的开关和排序
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/modules")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "模块配置")
public class AdminModuleController {

    private final FrontendModuleConfigService moduleService;

    @GetMapping
    @Operation(summary = "获取所有模块配置")
    public Result<?> list() {
        log.info("获取所有模块配置");
        return Result.success(moduleService.getAllList());
    }

    @PutMapping("/{moduleKey}")
    @Operation(summary = "更新单个模块配置")
    public Result<?> update(@PathVariable @Parameter(description = "模块标识") String moduleKey,
                            @RequestBody ModuleUpdateRequest req,
                            HttpServletRequest request) {
        log.info("更新模块配置: moduleKey={}", moduleKey);
        LogUtils.record("UPDATE_MODULE", "{\"moduleKey\": \"" + moduleKey + "\", \"enabled\": " + req.getEnabled() + "}", request);
        moduleService.update(moduleKey, req);
        return Result.success("模块配置更新成功", null);
    }

    @PutMapping("/sort")
    @Operation(summary = "批量更新模块排序")
    public Result<?> updateSort(@Valid @RequestBody ModuleSortRequest req) {
        log.info("批量更新模块排序");
        moduleService.updateSort(req);
        return Result.success("排序更新成功", null);
    }
}

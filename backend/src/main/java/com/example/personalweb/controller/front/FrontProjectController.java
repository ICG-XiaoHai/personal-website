package com.example.personalweb.controller.front;

import com.example.personalweb.dto.Result;
import com.example.personalweb.service.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 前台项目控制器
 * 提供前台作品展示功能
 */
@Slf4j
@RestController
@RequestMapping("/api/front/projects")
@RequiredArgsConstructor
@Tag(name = "前台项目")
public class FrontProjectController {

    private final ProjectService projectService;

    @GetMapping
    @Operation(summary = "获取公开作品列表")
    public Result<?> list(@RequestParam(defaultValue = "10") @Parameter(description = "返回条数") int size) {
        log.info("前台获取公开作品列表: size={}", size);
        return Result.success(projectService.getPublicList(size));
    }
}

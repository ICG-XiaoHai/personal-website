package com.example.personalweb.controller.front;

import com.example.personalweb.dto.Result;
import com.example.personalweb.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 前台分类控制器
 * 提供前台分类列表
 */
@Slf4j
@RestController
@RequestMapping("/api/front/categories")
@RequiredArgsConstructor
@Tag(name = "前台分类")
public class FrontCategoryController {

    private final CategoryService categoryService;

    @GetMapping
    @Operation(summary = "获取前台分类列表")
    public Result<?> list() {
        log.info("获取前台分类列表");
        return Result.success(categoryService.listAll());
    }
}

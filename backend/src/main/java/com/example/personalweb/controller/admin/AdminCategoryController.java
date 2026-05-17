package com.example.personalweb.controller.admin;

import com.example.personalweb.dto.CategoryRequest;
import com.example.personalweb.dto.Result;
import com.example.personalweb.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 分类管理控制器
 * 管理文章分类的增删改查操作
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/categories")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "分类管理")
public class AdminCategoryController {

    private final CategoryService categoryService;

    @GetMapping
    @Operation(summary = "获取分类列表")
    public Result<?> list() {
        log.info("获取分类列表");
        return Result.success(categoryService.listAll());
    }

    @PostMapping
    @Operation(summary = "创建分类")
    public Result<?> create(@Valid @RequestBody CategoryRequest req) {
        log.info("创建分类: name={}", req.getName());
        return Result.success("分类创建成功", categoryService.create(req));
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新分类")
    public Result<?> update(@PathVariable @Parameter(description = "分类ID") Integer id,
                            @Valid @RequestBody CategoryRequest req) {
        log.info("更新分类: id={}, name={}", id, req.getName());
        categoryService.update(id, req);
        return Result.success("分类更新成功", null);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除分类")
    public Result<?> delete(@PathVariable @Parameter(description = "分类ID") Integer id) {
        log.info("删除分类: id={}", id);
        categoryService.delete(id);
        return Result.success("分类删除成功", null);
    }
}

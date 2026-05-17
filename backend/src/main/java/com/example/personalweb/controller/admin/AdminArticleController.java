package com.example.personalweb.controller.admin;

import com.example.personalweb.dto.ArticleRequest;
import com.example.personalweb.dto.Result;
import com.example.personalweb.service.ArticleService;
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
 * 文章管理控制器
 * 管理文章的增删改查操作
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/articles")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "文章管理")
public class AdminArticleController {

    private final ArticleService articleService;

    @GetMapping
    @Operation(summary = "分页查询文章列表")
    public Result<?> list(@RequestParam(defaultValue = "1") @Parameter(description = "页码") int page,
                          @RequestParam(defaultValue = "10") @Parameter(description = "每页条数") int size,
                          @RequestParam(required = false) @Parameter(description = "状态筛选") Integer status,
                          @RequestParam(required = false) @Parameter(description = "关键词搜索") String keyword) {
        log.info("分页查询文章列表: page={}, size={}, status={}, keyword={}", page, size, status, keyword);
        return Result.success(articleService.getAdminList(page, size, status, keyword));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取文章详情")
    public Result<?> detail(@PathVariable @Parameter(description = "文章ID") Integer id) {
        log.info("获取文章详情: id={}", id);
        return Result.success(articleService.getAdminDetail(id));
    }

    @PostMapping
    @Operation(summary = "创建文章")
    public Result<?> create(@Valid @RequestBody ArticleRequest req) {
        log.info("创建文章: title={}", req.getTitle());
        return Result.success("文章创建成功", articleService.create(req));
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新文章")
    public Result<?> update(@PathVariable @Parameter(description = "文章ID") Integer id,
                        @Valid @RequestBody ArticleRequest req) {
        log.info("更新文章: id={}, title={}", id, req.getTitle());
        articleService.update(id, req);
        return Result.success("文章更新成功", null);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除文章")
    public Result<?> delete(@PathVariable @Parameter(description = "文章ID") Integer id,
                            HttpServletRequest request) {
        log.info("删除文章: id={}", id);
        LogUtils.record("DELETE_ARTICLE", "{\"articleId\": " + id + "}", request);
        articleService.delete(id);
        return Result.success("文章删除成功", null);
    }
}

package com.example.personalweb.controller.front;

import com.example.personalweb.dto.Result;
import com.example.personalweb.service.ArticleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 前台文章控制器
 * 提供前台文章浏览功能
 */
@Slf4j
@RestController
@RequestMapping("/api/front/articles")
@RequiredArgsConstructor
@Tag(name = "前台文章")
public class FrontArticleController {

    private final ArticleService articleService;

    @GetMapping
    @Operation(summary = "分页查询已发布文章列表")
    public Result<?> list(@RequestParam(defaultValue = "1") @Parameter(description = "页码") int page,
                          @RequestParam(defaultValue = "10") @Parameter(description = "每页条数") int size,
                          @RequestParam(required = false) @Parameter(description = "分类ID筛选") Integer categoryId,
                          @RequestParam(required = false) @Parameter(description = "标签筛选") String tag,
                          @RequestParam(required = false) @Parameter(description = "关键词搜索") String keyword) {
        log.info("前台分页查询已发布文章: page={}, size={}, categoryId={}, tag={}, keyword={}", page, size, categoryId, tag, keyword);
        return Result.success(articleService.getPublishedList(page, size, categoryId, tag, keyword));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取文章详情")
    public Result<?> detail(@PathVariable @Parameter(description = "文章ID") Integer id) {
        log.info("前台获取文章详情: id={}", id);
        return Result.success(articleService.getDetail(id));
    }
}

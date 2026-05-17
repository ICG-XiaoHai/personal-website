package com.example.personalweb.controller.admin;

import com.example.personalweb.dto.ProjectRequest;
import com.example.personalweb.dto.Result;
import com.example.personalweb.service.ProjectService;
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
 * 项目管理控制器
 * 管理作品项目的增删改查操作
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/projects")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "项目管理")
public class AdminProjectController {

    private final ProjectService projectService;

    @GetMapping
    @Operation(summary = "分页查询项目列表")
    public Result<?> list(@RequestParam(defaultValue = "1") @Parameter(description = "页码") int page,
                          @RequestParam(defaultValue = "10") @Parameter(description = "每页条数") int size) {
        log.info("分页查询项目列表: page={}, size={}", page, size);
        return Result.success(projectService.getAdminList(page, size));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取项目详情")
    public Result<?> detail(@PathVariable @Parameter(description = "项目ID") Integer id) {
        log.info("获取项目详情: id={}", id);
        return Result.success(projectService.getById(id));
    }

    @PostMapping
    @Operation(summary = "创建项目")
    public Result<?> create(@Valid @RequestBody ProjectRequest req) {
        log.info("创建项目: name={}", req.getName());
        return Result.success("作品创建成功", projectService.create(req));
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新项目")
    public Result<?> update(@PathVariable @Parameter(description = "项目ID") Integer id,
                        @Valid @RequestBody ProjectRequest req) {
        log.info("更新项目: id={}, name={}", id, req.getName());
        projectService.update(id, req);
        return Result.success("作品更新成功", null);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除项目")
    public Result<?> delete(@PathVariable @Parameter(description = "项目ID") Integer id,
                            HttpServletRequest request) {
        log.info("删除项目: id={}", id);
        LogUtils.record("DELETE_PROJECT", "{\"projectId\": " + id + "}", request);
        projectService.delete(id);
        return Result.success("作品删除成功", null);
    }
}

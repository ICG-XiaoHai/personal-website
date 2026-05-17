package com.example.personalweb.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.personalweb.dto.Result;
import com.example.personalweb.entity.OperationLog;
import com.example.personalweb.mapper.OperationLogMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/admin/logs")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "操作日志")
public class AdminLogController {

    private final OperationLogMapper operationLogMapper;

    @GetMapping
    @Operation(summary = "分页查询操作日志")
    public Result<?> list(
            @RequestParam(defaultValue = "1") @Parameter(description = "页码") int page,
            @RequestParam(defaultValue = "20") @Parameter(description = "每页条数") int size,
            @RequestParam(required = false) @Parameter(description = "操作类型筛选") String operation) {
        log.info("查询操作日志: page={}, size={}, operation={}", page, size, operation);

        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(operation)) {
            wrapper.eq(OperationLog::getOperation, operation);
        }
        wrapper.orderByDesc(OperationLog::getCreatedAt);

        Page<OperationLog> pageResult = operationLogMapper.selectPage(new Page<>(page, size), wrapper);
        return Result.success(pageResult);
    }
}
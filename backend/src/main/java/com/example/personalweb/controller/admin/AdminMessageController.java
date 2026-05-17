package com.example.personalweb.controller.admin;

import com.example.personalweb.dto.MessageReviewRequest;
import com.example.personalweb.dto.Result;
import com.example.personalweb.service.ContactMessageService;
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
 * 留言管理控制器
 * 管理访客留言的审核与删除
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/messages")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "留言管理")
public class AdminMessageController {

    private final ContactMessageService messageService;

    @GetMapping
    @Operation(summary = "分页查询留言列表")
    public Result<?> list(@RequestParam(defaultValue = "1") @Parameter(description = "页码") int page,
                          @RequestParam(defaultValue = "10") @Parameter(description = "每页条数") int size,
                          @RequestParam(required = false) @Parameter(description = "状态筛选") Integer status) {
        log.info("分页查询留言列表: page={}, size={}, status={}", page, size, status);
        return Result.success(messageService.getAdminList(page, size, status));
    }

    @PutMapping("/{id}/review")
    @Operation(summary = "审核留言")
    public Result<?> review(@PathVariable @Parameter(description = "留言ID") Integer id,
                            @Valid @RequestBody MessageReviewRequest req) {
        log.info("审核留言: id={}, status={}", id, req.getStatus());
        messageService.review(id, req);
        return Result.success("审核完成", null);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除留言")
    public Result<?> delete(@PathVariable @Parameter(description = "留言ID") Integer id,
                            HttpServletRequest request) {
        log.info("删除留言: id={}", id);
        LogUtils.record("DELETE_MESSAGE", "{\"messageId\": " + id + "}", request);
        messageService.delete(id);
        return Result.success("留言删除成功", null);
    }
}

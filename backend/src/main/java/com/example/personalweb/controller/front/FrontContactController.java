package com.example.personalweb.controller.front;

import com.example.personalweb.dto.ContactRequest;
import com.example.personalweb.dto.Result;
import com.example.personalweb.service.ContactMessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 前台留言控制器
 * 处理访客留言提交和已审核留言展示
 */
@Slf4j
@RestController
@RequestMapping("/api/front/contact")
@RequiredArgsConstructor
@Tag(name = "前台留言")
public class FrontContactController {

    private final ContactMessageService contactMessageService;

    @PostMapping
    @Operation(summary = "提交留言")
    public Result<?> submit(@Valid @RequestBody ContactRequest req, HttpServletRequest request) {
        String ip = request.getRemoteAddr();
        log.info("访客提交留言: name={}, email={}, ip={}", req.getName(), req.getEmail(), ip);
        contactMessageService.submitMessage(req.getName(), req.getEmail(), req.getContent(), ip);
        return Result.success("留言提交成功，等待审核后展示", null);
    }

    @GetMapping("/messages")
    @Operation(summary = "获取已审核留言列表")
    public Result<?> listApproved(
            @RequestParam(defaultValue = "1") @Parameter(description = "页码") int page,
            @RequestParam(defaultValue = "10") @Parameter(description = "每页条数") int size) {
        log.info("前台获取已审核留言列表: page={}, size={}", page, size);
        return Result.success(contactMessageService.getApprovedList(page, size));
    }
}

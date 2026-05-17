package com.example.personalweb.controller.admin;

import com.example.personalweb.dto.LoginRequest;
import com.example.personalweb.dto.Result;
import com.example.personalweb.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * 后台认证控制器
 * 处理管理员登录和当前用户信息获取
 */
@Slf4j
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Tag(name = "后台认证")
public class AdminAuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "管理员登录")
    public Result<?> login(@Valid @RequestBody LoginRequest req) {
        log.info("管理员登录请求: username={}", req.getUsername());
        return Result.success("登录成功", authService.login(req));
    }

    @GetMapping("/current-user")
    @Operation(summary = "获取当前登录用户信息")
    public Result<?> currentUser(Authentication authentication) {
        if (authentication == null) {
            log.warn("获取当前用户信息失败: 未登录");
            return Result.error(401, "未登录");
        }
        log.info("获取当前登录用户信息: username={}", authentication.getName());
        return Result.success(authService.getCurrentUser(authentication.getName()));
    }
}

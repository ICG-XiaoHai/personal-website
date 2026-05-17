package com.example.personalweb.controller.admin;

import com.example.personalweb.dto.Result;
import com.example.personalweb.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 后台账号设置控制器
 * 处理管理员账号信息查看、用户名修改、密码修改
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/account")
@RequiredArgsConstructor
@Tag(name = "后台账号设置")
public class AdminAccountController {

    private final AuthService authService;

    @GetMapping
    @Operation(summary = "获取当前管理员账号信息")
    public Result<?> getAccountInfo(Authentication authentication) {
        if (authentication == null) {
            return Result.error(401, "未登录");
        }
        String username = authentication.getName();
        log.info("获取账号信息: username={}", username);
        return Result.success(authService.getCurrentAdminInfo(username));
    }

    @PutMapping("/username")
    @Operation(summary = "修改管理员用户名")
    public Result<?> updateUsername(@RequestBody Map<String, String> body, Authentication authentication) {
        if (authentication == null) {
            return Result.error(401, "未登录");
        }
        String oldUsername = authentication.getName();
        String newUsername = body.get("newUsername");
        if (newUsername == null || newUsername.trim().isEmpty()) {
            return Result.error("新用户名不能为空");
        }
        newUsername = newUsername.trim();
        authService.updateUsername(oldUsername, newUsername);
        log.info("用户名修改成功: {} -> {}", oldUsername, newUsername);
        return Result.success("用户名修改成功，请重新登录", null);
    }

    @PutMapping("/password")
    @Operation(summary = "修改管理员密码")
    public Result<?> changePassword(@RequestBody ChangePasswordRequest req, Authentication authentication) {
        if (authentication == null) {
            return Result.error(401, "未登录");
        }
        String username = authentication.getName();
        authService.changePassword(username, req.getOldPassword(), req.getNewPassword());
        log.info("密码修改成功: username={}", username);
        return Result.success("密码修改成功，请重新登录", null);
    }

    @Data
    public static class ChangePasswordRequest {
        private String oldPassword;
        private String newPassword;
    }
}
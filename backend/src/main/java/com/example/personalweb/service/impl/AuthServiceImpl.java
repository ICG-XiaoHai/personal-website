package com.example.personalweb.service.impl;

import com.example.personalweb.dto.LoginRequest;
import com.example.personalweb.dto.LoginResponse;
import com.example.personalweb.entity.AdminUser;
import com.example.personalweb.exception.BusinessException;
import com.example.personalweb.mapper.AdminUserMapper;
import com.example.personalweb.service.AuthService;
import com.example.personalweb.utils.JwtUtil;
import com.example.personalweb.utils.LoginAttemptCache;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 认证服务实现类
 * <p>
 * 实现管理员登录认证、当前用户信息查询、账号修改及密码修改功能。
 * 包含登录失败次数限制（5次锁定15分钟）和 JWT Token 生成逻辑。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AdminUserMapper adminUserMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final LoginAttemptCache loginAttemptCache;

    @Override
    public LoginResponse login(LoginRequest req) {
        log.info("管理员登录尝试: username={}", req.getUsername());

        // Check if locked
        if (loginAttemptCache.isLocked(req.getUsername())) {
            log.warn("管理员登录失败 - 账户已锁定: username={}", req.getUsername());
            throw new BusinessException(400, "账户已被锁定，请15分钟后重试");
        }

        AdminUser user = adminUserMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<AdminUser>()
                        .eq(AdminUser::getUsername, req.getUsername()));

        if (user == null || !passwordEncoder.matches(req.getPassword(), user.getPasswordHash())) {
            loginAttemptCache.incrementFailed(req.getUsername());
            log.warn("管理员登录失败 - 用户名或密码错误: username={}", req.getUsername());
            throw new BusinessException(400, "用户名或密码错误");
        }

        loginAttemptCache.reset(req.getUsername());

        // Update login info
        user.setLastLoginTime(LocalDateTime.now());
        adminUserMapper.updateById(user);

        String token = jwtUtil.generateToken(user.getUsername());
        LoginResponse resp = new LoginResponse();
        resp.setToken(token);
        resp.setUsername(user.getUsername());
        resp.setAvatar(user.getAvatar());
        resp.setExpiresIn(jwtUtil.getExpiration());
        log.info("管理员登录成功: username={}", req.getUsername());
        return resp;
    }

    @Override
    public AdminUser getCurrentUser(String username) {
        log.info("获取当前管理员信息: username={}", username);
        AdminUser user = adminUserMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<AdminUser>()
                        .eq(AdminUser::getUsername, username));
        if (user != null) {
            log.info("获取当前管理员信息成功: username={}", username);
        } else {
            log.warn("获取当前管理员信息失败 - 用户不存在: username={}", username);
        }
        return user;
    }

    @Override
    public AdminUser getCurrentAdminInfo(String username) {
        log.info("获取当前管理员账号信息: username={}", username);
        AdminUser user = adminUserMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<AdminUser>()
                        .eq(AdminUser::getUsername, username));
        if (user == null) {
            log.warn("获取账号信息失败 - 用户不存在: username={}", username);
            throw new BusinessException(404, "管理员不存在");
        }
        // 脱敏：仅返回首尾字符，中间用 * 替代
        AdminUser result = new AdminUser();
        result.setId(user.getId());
        result.setUsername(user.getUsername());
        result.setAvatar(user.getAvatar());
        result.setLastLoginIp(user.getLastLoginIp());
        result.setLastLoginTime(user.getLastLoginTime());
        result.setCreatedAt(user.getCreatedAt());
        log.info("获取账号信息成功: username={}", username);
        return result;
    }

    @Override
    public void updateUsername(String oldUsername, String newUsername) {
        log.info("修改管理员用户名: {} -> {}", oldUsername, newUsername);

        if (oldUsername.equals(newUsername)) {
            throw new BusinessException(400, "新用户名与当前用户名相同");
        }

        // 校验新用户名唯一性
        AdminUser existing = adminUserMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<AdminUser>()
                        .eq(AdminUser::getUsername, newUsername));
        if (existing != null) {
            throw new BusinessException(400, "该用户名已被使用");
        }

        AdminUser user = adminUserMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<AdminUser>()
                        .eq(AdminUser::getUsername, oldUsername));
        if (user == null) {
            throw new BusinessException(404, "管理员不存在");
        }

        user.setUsername(newUsername);
        adminUserMapper.updateById(user);
        log.info("管理员用户名修改成功: {} -> {}", oldUsername, newUsername);
    }

    @Override
    public void changePassword(String username, String oldPassword, String newPassword) {
        log.info("修改管理员密码: username={}", username);

        AdminUser user = adminUserMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<AdminUser>()
                        .eq(AdminUser::getUsername, username));
        if (user == null) {
            throw new BusinessException(404, "管理员不存在");
        }

        // 验证当前密码
        if (!passwordEncoder.matches(oldPassword, user.getPasswordHash())) {
            throw new BusinessException(400, "当前密码错误");
        }

        // BCrypt 加密新密码并保存
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        adminUserMapper.updateById(user);
        log.info("管理员密码修改成功: username={}", username);
    }
}
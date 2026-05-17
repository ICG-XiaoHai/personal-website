package com.example.personalweb.service;

import com.example.personalweb.dto.LoginRequest;
import com.example.personalweb.dto.LoginResponse;
import com.example.personalweb.entity.AdminUser;

/**
 * 认证服务接口
 * <p>
 * 提供管理员登录认证、当前用户信息查询、账号修改及密码修改功能。
 * 包含登录失败次数限制和账户锁定机制。
 */
public interface AuthService {

    /**
     * 管理员登录
     * <p>
     * 验证用户名和密码，校验登录失败次数限制，
     * 登录成功后返回 JWT Token。
     *
     * @param req 登录请求（用户名、密码）
     * @return 登录响应（Token、用户名、头像、过期时间）
     */
    LoginResponse login(LoginRequest req);

    /**
     * 根据用户名获取当前管理员信息
     *
     * @param username 用户名
     * @return 管理员用户实体
     */
    AdminUser getCurrentUser(String username);

    /**
     * 获取当前管理员账号信息（用户名脱敏显示）
     *
     * @param username 当前登录用户名
     * @return 管理员用户实体（不含密码哈希）
     */
    AdminUser getCurrentAdminInfo(String username);

    /**
     * 修改管理员用户名
     * <p>
     * 校验新用户名的唯一性，更新用户名并同步更新 JWT Token 关联。
     *
     * @param oldUsername 旧用户名
     * @param newUsername 新用户名
     */
    void updateUsername(String oldUsername, String newUsername);

    /**
     * 修改管理员密码
     * <p>
     * 验证当前密码正确性后，使用 BCrypt 算法加密新密码并持久化。
     *
     * @param username    当前登录用户名
     * @param oldPassword 当前密码
     * @param newPassword 新密码
     */
    void changePassword(String username, String oldPassword, String newPassword);
}
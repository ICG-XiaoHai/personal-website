package com.example.personalweb.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;

/**
 * 登录尝试缓存
 * 基于ConcurrentHashMap实现的防暴力破解机制
 * 同一用户名连续失败5次后锁定15分钟
 */
@Slf4j
@Component
public class LoginAttemptCache {

    private static final int MAX_ATTEMPTS = 5;
    private static final long LOCK_DURATION_MS = 15 * 60 * 1000; // 15 minutes

    private final ConcurrentHashMap<String, AttemptInfo> cache = new ConcurrentHashMap<>();

    /**
     * 检查用户名是否被锁定
     *
     * @param username 用户名
     * @return true表示已锁定，false表示未锁定
     */
    public boolean isLocked(String username) {
        AttemptInfo info = cache.get(username);
        if (info == null) return false;
        if (info.failedCount >= MAX_ATTEMPTS) {
            if (System.currentTimeMillis() - info.lastAttemptTime < LOCK_DURATION_MS) {
                log.warn("登录被锁定: username={}, 失败次数={}", username, info.failedCount);
                return true;
            }
            cache.remove(username);
        }
        return false;
    }

    /**
     * 增加登录失败次数
     *
     * @param username 用户名
     */
    public void incrementFailed(String username) {
        AttemptInfo info = cache.computeIfAbsent(username, k -> new AttemptInfo());
        info.failedCount++;
        info.lastAttemptTime = System.currentTimeMillis();
        log.warn("登录失败: username={}, 当前失败次数={}", username, info.failedCount);
    }

    /**
     * 重置登录尝试记录（登录成功后调用）
     *
     * @param username 用户名
     */
    public void reset(String username) {
        cache.remove(username);
    }

    private static class AttemptInfo {
        int failedCount;
        long lastAttemptTime;
    }
}

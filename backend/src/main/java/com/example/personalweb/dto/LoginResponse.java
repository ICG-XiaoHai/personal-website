package com.example.personalweb.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 登录响应
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {
    
    // JWT令牌
    @Schema(description = "JWT令牌", required = true)
    private String token;
    
    // 用户名
    @Schema(description = "用户名", required = true)
    private String username;
    
    // 头像URL
    @Schema(description = "头像URL")
    private String avatar;
    
    // 过期时间(秒)
    @Schema(description = "过期时间(秒)", required = true)
    private long expiresIn;
}

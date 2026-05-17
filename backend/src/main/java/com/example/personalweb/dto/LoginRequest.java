package com.example.personalweb.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 登录请求参数
 */
@Data
public class LoginRequest {
    
    // 用户名
    @NotBlank(message = "用户名不能为空")
    @Size(max = 50)
    @Schema(description = "用户名", required = true)
    private String username;

    // 密码
    @NotBlank(message = "密码不能为空")
    @Size(max = 100)
    @Schema(description = "密码", required = true)
    private String password;
}

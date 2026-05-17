package com.example.personalweb.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 留言提交请求
 */
@Data
public class ContactRequest {
    
    // 姓名
    @NotBlank(message = "姓名不能为空")
    @Size(max = 50)
    @Schema(description = "姓名", required = true)
    private String name;

    // 邮箱
    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    @Size(max = 100)
    @Schema(description = "邮箱", required = true)
    private String email;

    // 留言内容
    @NotBlank(message = "留言内容不能为空")
    @Size(max = 2000)
    @Schema(description = "留言内容", required = true)
    private String content;
}

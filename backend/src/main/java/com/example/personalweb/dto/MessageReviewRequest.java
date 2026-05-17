package com.example.personalweb.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 留言审核请求
 */
@Data
public class MessageReviewRequest {
    
    // 审核状态(0-待审核, 1-已通过, 2-已拒绝)
    @NotNull(message = "审核状态不能为空")
    @Schema(description = "审核状态(0-待审核, 1-已通过, 2-已拒绝)", required = true)
    private Integer status;

    // 回复内容
    @Size(max = 2000)
    @Schema(description = "回复内容")
    private String replyContent;
}

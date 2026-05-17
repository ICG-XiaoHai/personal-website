package com.example.personalweb.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 仪表盘统计数据
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "仪表盘统计数据")
public class DashboardDTO {

    @Schema(description = "文章数量")
    private Long articleCount;

    @Schema(description = "作品数量")
    private Long projectCount;

    @Schema(description = "待审核留言数")
    private Long pendingMessageCount;

    @Schema(description = "最后登录时间")
    private LocalDateTime lastLoginTime;
}
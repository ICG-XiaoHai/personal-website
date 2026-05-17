package com.example.personalweb.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.personalweb.dto.DashboardDTO;
import com.example.personalweb.dto.Result;
import com.example.personalweb.entity.AdminUser;
import com.example.personalweb.entity.Article;
import com.example.personalweb.entity.ContactMessage;
import com.example.personalweb.entity.Project;
import com.example.personalweb.mapper.AdminUserMapper;
import com.example.personalweb.mapper.ArticleMapper;
import com.example.personalweb.mapper.ContactMessageMapper;
import com.example.personalweb.mapper.ProjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

/**
 * 仪表盘控制器
 * 提供后台首页统计数据
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "仪表盘")
public class AdminDashboardController {

    private final ArticleMapper articleMapper;
    private final ProjectMapper projectMapper;
    private final ContactMessageMapper contactMessageMapper;
    private final AdminUserMapper adminUserMapper;

    @GetMapping
    @Operation(summary = "获取仪表盘统计数据")
    public Result<DashboardDTO> stats() {
        log.info("获取仪表盘统计数据");

        Long articleCount = articleMapper.selectCount(
                new LambdaQueryWrapper<Article>()
                        .eq(Article::getStatus, 1));

        Long projectCount = projectMapper.selectCount(
                new LambdaQueryWrapper<Project>()
                        .eq(Project::getEnabled, 1));

        Long pendingMessageCount = contactMessageMapper.selectCount(
                new LambdaQueryWrapper<ContactMessage>()
                        .eq(ContactMessage::getStatus, 0));

        LambdaQueryWrapper<AdminUser> wrapper = new LambdaQueryWrapper<AdminUser>()
                .isNotNull(AdminUser::getLastLoginTime)
                .orderByDesc(AdminUser::getLastLoginTime)
                .last("LIMIT 1");
        AdminUser adminUser = adminUserMapper.selectOne(wrapper);
        LocalDateTime lastLoginTime = adminUser != null ? adminUser.getLastLoginTime() : null;

        DashboardDTO dto = new DashboardDTO(articleCount, projectCount, pendingMessageCount, lastLoginTime);
        return Result.success(dto);
    }
}
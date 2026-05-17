package com.example.personalweb.controller.admin;

import com.example.personalweb.dto.Result;
import com.example.personalweb.entity.Friend;
import com.example.personalweb.service.FriendService;
import com.example.personalweb.utils.LogUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/admin/friends")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "友链管理")
public class AdminFriendController {

    private final FriendService friendService;

    @GetMapping
    @Operation(summary = "分页查询友链列表")
    public Result<?> list(
            @RequestParam(defaultValue = "1") @Parameter(description = "页码") int page,
            @RequestParam(defaultValue = "10") @Parameter(description = "每页条数") int size) {
        log.info("分页查询友链列表: page={}, size={}", page, size);
        return Result.success(friendService.getAdminList(page, size));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取友链详情")
    public Result<?> detail(@PathVariable @Parameter(description = "友链ID") Integer id) {
        return Result.success(friendService.getById(id));
    }

    @PostMapping
    @Operation(summary = "创建友链")
    public Result<?> create(@Valid @RequestBody Friend friend) {
        return Result.success("友链创建成功", friendService.create(friend));
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新友链")
    public Result<?> update(@PathVariable Integer id, @Valid @RequestBody Friend friend) {
        friendService.update(id, friend);
        return Result.success("友链更新成功", null);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除友链")
    public Result<?> delete(@PathVariable Integer id,
                            HttpServletRequest request) {
        LogUtils.record("DELETE_FRIEND", "{\"friendId\": " + id + "}", request);
        friendService.delete(id);
        return Result.success("友链删除成功", null);
    }
}
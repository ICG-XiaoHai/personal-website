package com.example.personalweb.controller.front;

import com.example.personalweb.dto.Result;
import com.example.personalweb.entity.Friend;
import com.example.personalweb.service.FriendService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/front/friends")
@RequiredArgsConstructor
@Tag(name = "前台友链")
public class FrontFriendController {

    private final FriendService friendService;

    @GetMapping
    @Operation(summary = "获取公开友链列表")
    public Result<List<Friend>> list() {
        log.info("前台获取友链列表");
        return Result.success(friendService.getPublicList());
    }
}
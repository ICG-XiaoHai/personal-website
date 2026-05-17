package com.example.personalweb.controller.admin;

import com.example.personalweb.dto.Result;
import com.example.personalweb.exception.BusinessException;
import com.example.personalweb.service.FileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件上传控制器
 * 管理图片和音频文件的上传
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/upload")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "文件上传")
public class AdminFileController {

    private final FileService fileService;

    @PostMapping
    @Operation(summary = "文件上传")
    public Result<?> upload(@RequestParam("file") @Parameter(description = "上传文件") MultipartFile file,
                            @RequestParam(value = "type", defaultValue = "image") @Parameter(description = "文件类型(image/music)") String type) {
        log.info("文件上传: fileName={}, type={}, size={}", file.getOriginalFilename(), type, file.getSize());
        try {
            return Result.success("上传成功", fileService.upload(file, type));
        } catch (BusinessException e) {
            log.warn("文件上传业务异常: code={}, message={}", e.getCode(), e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("文件上传系统异常: fileName={}, error={}", file.getOriginalFilename(), e.getMessage(), e);
            throw new BusinessException(500, "文件上传失败: " + e.getMessage());
        }
    }
}

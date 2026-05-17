package com.example.personalweb.service.impl;

import com.example.personalweb.exception.BusinessException;
import com.example.personalweb.service.FileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 文件服务实现类
 * <p>
 * 实现文件上传功能，支持图片（jpg/png/webp）和音频（mp3）两种类型。
 * 包含文件格式校验、大小限制（图片最大5MB，音频最大10MB）、
 * 按日期分目录存储，返回文件访问URL等信息。
 */
@Slf4j
@Service
public class FileServiceImpl implements FileService {

    @Value("${app.upload.base-path:./uploads}")
    private String basePath;

    @Value("${app.upload.image-path:images}")
    private String imagePath;

    @Value("${app.upload.music-path:music}")
    private String musicPath;

    private static final Set<String> IMAGE_EXTENSIONS = Set.of(".jpg", ".jpeg", ".png", ".webp");
    private static final Set<String> MUSIC_EXTENSIONS = Set.of(".mp3", ".mp4", ".flac");
    private static final long IMAGE_MAX_SIZE = 5 * 1024 * 1024; // 5MB
    private static final long MUSIC_MAX_SIZE = 100 * 1024 * 1024; // 100MB

    @Override
    public Map<String, Object> upload(MultipartFile file, String type) {
        log.info("文件上传请求: type={}, originalFilename={}, size={}", type, file.getOriginalFilename(), file.getSize());

        if (file.isEmpty()) {
            log.warn("文件上传失败 - 文件不能为空");
            throw new BusinessException(400, "文件不能为空");
        }

        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
        }

        if ("music".equals(type)) {
            if (!MUSIC_EXTENSIONS.contains(extension)) {
                log.warn("文件上传失败 - 不支持的音频格式: extension={}", extension);
                throw new BusinessException(400, "不支持的文件格式，音频仅允许 mp3/mp4/flac");
            }
            if (file.getSize() > MUSIC_MAX_SIZE) {
                log.warn("文件上传失败 - 音频文件超过大小限制: size={}", file.getSize());
                throw new BusinessException(400, "文件大小超过限制，音频最大 100MB");
            }
        } else {
            if (!IMAGE_EXTENSIONS.contains(extension)) {
                log.warn("文件上传失败 - 不支持的图片格式: extension={}", extension);
                throw new BusinessException(400, "不支持的文件格式，图片仅允许 jpg/png/webp");
            }
            if (file.getSize() > IMAGE_MAX_SIZE) {
                log.warn("文件上传失败 - 图片文件超过大小限制: size={}", file.getSize());
                throw new BusinessException(400, "文件大小超过限制，图片最大 5MB");
            }
        }

        String dateDir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM"));
        String subDir = "music".equals(type) ? musicPath : imagePath;
        String fileName = originalFilename != null ? originalFilename : (UUID.randomUUID().toString() + extension);

        try {
            Path dir = Paths.get(basePath, subDir, dateDir);
            Files.createDirectories(dir);
            Path target = dir.resolve(fileName);
            file.transferTo(target.toFile());

            String url = "/uploads/" + subDir + "/" + dateDir + "/" + fileName;

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("url", url);
            result.put("fileName", fileName);
            result.put("fileSize", file.getSize());
            result.put("fileType", file.getContentType());
            log.info("文件上传成功: url={}, fileName={}, fileSize={}", url, fileName, file.getSize());
            return result;
        } catch (IOException e) {
            log.error("文件上传失败 - IO异常: fileName={}, error={}", originalFilename, e.getMessage(), e);
            throw new BusinessException(500, "文件上传失败: " + e.getMessage());
        } catch (Exception e) {
            log.error("文件上传失败 - 未知异常: fileName={}, error={}", originalFilename, e.getMessage(), e);
            throw new BusinessException(500, "文件上传失败: " + e.getMessage());
        }
    }

    @Override
    public boolean deleteFile(String fileUrl) {
        if (fileUrl == null || fileUrl.isBlank()) {
            return false;
        }

        String relativePath;
        if (fileUrl.startsWith("/uploads/")) {
            relativePath = fileUrl.substring("/uploads/".length());
        } else if (fileUrl.startsWith("uploads/")) {
            relativePath = fileUrl.substring("uploads/".length());
        } else {
            log.warn("文件删除跳过 - URL 格式不匹配: {}", fileUrl);
            return false;
        }

        try {
            Path baseDir = Paths.get(basePath).toRealPath();
            Path targetFile = baseDir.resolve(relativePath).normalize();

            if (!targetFile.startsWith(baseDir)) {
                log.warn("文件删除拒绝 - 路径穿越风险: {} → {}", fileUrl, targetFile);
                return false;
            }

            if (!Files.exists(targetFile)) {
                log.warn("文件删除跳过 - 文件不存在: {}", targetFile);
                return false;
            }

            Files.delete(targetFile);
            log.info("文件删除成功: {}", targetFile);
            return true;
        } catch (IOException e) {
            log.error("文件删除失败 - IO异常: url={}, error={}", fileUrl, e.getMessage(), e);
            return false;
        }
    }
}

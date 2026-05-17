package com.example.personalweb.service;

import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * 文件服务接口
 * <p>
 * 提供文件上传功能，支持图片（jpg/png/webp）和音频（mp3）两种类型。
 * 包含文件格式校验、大小限制及按日期分目录存储。
 */
public interface FileService {

    /**
     * 上传文件
     * <p>
     * 根据文件类型进行格式和大小校验，
     * 按日期分目录存储，返回文件访问URL等信息。
     *
     * @param file 上传的文件
     * @param type 文件类型（"image" 或 "music"）
     * @return 包含文件URL、文件名、文件大小等信息的映射
     */
    Map<String, Object> upload(MultipartFile file, String type);

    /**
     * 根据文件 URL 删除对应的磁盘文件
     * <p>
     * 将形如 {@code /uploads/music/2026/05/song.mp3} 的 URL
     * 映射为文件系统绝对路径并删除。
     * 文件不存在时仅记录 warn 日志，不抛异常。
     *
     * @param fileUrl 文件访问 URL（如 /uploads/music/2026/05/song.mp3）
     * @return true 表示文件被成功删除，false 表示文件不存在
     */
    boolean deleteFile(String fileUrl);
}

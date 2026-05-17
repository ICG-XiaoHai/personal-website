package com.example.personalweb.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 文件上传结果
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FileUploadResult {
    
    // 文件访问URL
    @Schema(description = "文件访问URL", required = true)
    private String url;
    
    // 文件名
    @Schema(description = "文件名", required = true)
    private String fileName;
    
    // 文件大小(字节)
    @Schema(description = "文件大小(字节)", required = true)
    private long fileSize;
    
    // 文件类型
    @Schema(description = "文件类型", required = true)
    private String fileType;
}

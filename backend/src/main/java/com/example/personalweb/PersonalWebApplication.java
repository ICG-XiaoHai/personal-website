package com.example.personalweb;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 个人品牌网站 - Spring Boot应用启动类
 * 前后端分离架构，提供后台管理API和前台公开API
 */
@SpringBootApplication
public class PersonalWebApplication {

    /**
     * 应用入口
     *
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(PersonalWebApplication.class, args);
    }
}

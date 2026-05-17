package com.example.personalweb.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Knife4j API文档配置类
 * 配置OpenAPI 3.0规范文档信息，用于生成和展示API接口文档
 */
@Configuration
public class Knife4jConfig {

    /**
     * 自定义OpenAPI文档信息
     * 设置文档标题、版本、描述和联系人信息
     *
     * @return OpenAPI配置实例
     */
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("个人网站 API 文档")
                        .version("1.0.0")
                        .description("个人品牌网站前后端分离接口文档")
                        .contact(new Contact()
                                .name("Admin")
                                .email("admin@example.com")));
    }
}

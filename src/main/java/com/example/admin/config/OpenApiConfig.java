package com.example.admin.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 接口文档配置（Knife4j / OpenAPI 3）。
 * 访问 http://localhost:8080/doc.html 查看。
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI adminOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("admin-rbac-base 接口文档")
                        .description("通用后台管理底座：登录鉴权 + RBAC 权限 + 操作日志")
                        .version("1.0.0"))
                // 在文档页填一次 token，后面的接口会自动带上 satoken 请求头
                .components(new Components().addSecuritySchemes("satoken",
                        new SecurityScheme()
                                .type(SecurityScheme.Type.APIKEY)
                                .in(SecurityScheme.In.HEADER)
                                .name("satoken")))
                // 全局声明：所有接口都需要带上 satoken 头（文档页才会真的把 Authorize 里的值发出去）
                .addSecurityItem(new SecurityRequirement().addList("satoken"));
    }
}

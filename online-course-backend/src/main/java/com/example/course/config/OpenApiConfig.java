package com.example.course.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger 文档配置，启动后访问 http://localhost:8080/swagger-ui.html
 *
 * 右上角 Authorize 里填 token 就能测需要登录的接口。
 */
@Configuration
public class OpenApiConfig {

    private static final String SCHEME = "BearerAuth";

    @Bean
    public OpenAPI courseOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("在线课程学习系统 API")
                        .version("1.0.0")
                        .description("课程 / 课时 / 作业 / 测试 接口文档"))
                .addSecurityItem(new SecurityRequirement().addList(SCHEME))
                .components(new Components().addSecuritySchemes(SCHEME,
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}

package com.example.aop.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("AOP 테스트 API")
                        .version("1.0.0")
                        .description("Spring Boot AOP 기능 테스트를 위한 API 문서")
                        .contact(new Contact()
                                .name("AOP Test Project")
                                .email("test@example.com")));
    }
}

package org.alev.erop.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


/**
 * 配置swaager-ui 方便查看接口调试
* */
@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI blogOpenAPI() {
        String schemeName = "BearerAuth";
        return new OpenAPI()
                .info(new Info()
                        .title("Alex Blog API")
                        .version("1.0.0")
                        .description("Alex.DEV 博客后端接口")
                        .contact(new Contact()
                                .name("Erop")
                                .email("yangkaihu@yeah.net")
                                .url("http://github.com"))
                        .license(new License()
                                .name("apache 2.0")
                                .url("http://springdoc.org")));
    }
}
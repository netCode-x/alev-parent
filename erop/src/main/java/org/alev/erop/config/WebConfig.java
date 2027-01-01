package org.alev.erop.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.function.Predicate;

/**
 * 解决跨域（CORS）、静态资源映射、自定义拦截器、参数解析器、格式化器
 * WebConfig：决定进来的请求 MVC 层怎么处理，负责跨域、静态资源映射、拦截器
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    /**
     * 重写 addCorsMappings 方法，该方法用于配置跨域资源共享（CORS）规则
     * @param registry
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")

                .allowedOrigins(
                        "https://www.netcdoe-x.top",
                        "http://localhost:8899",
                        "http://localhost:3000"
                )
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(false)
                .maxAge(3600);
    }
}
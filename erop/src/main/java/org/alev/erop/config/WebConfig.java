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
     * 统一访问路径配置 以 api 为前缀
     * @param configurer
     */
   /* @Override
    public void configurePathMatch(PathMatchConfigurer configurer) {
        // 为所有 @RestController 统一添加 /api 前缀
        configurer.addPathPrefix("/api", clazz -> clazz.isAnnotationPresent(RestController.class));
    }*/

    /**
     * 重写 addCorsMappings 方法，该方法用于配置跨域资源共享（CORS）规则
     * @param registry
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")

                .allowedOrigins(
                        "https://alev-blog.vercel.app"
                )
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(false)
                .maxAge(3600);
    }
}
package com.pointmall.config;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;

@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;

    @Value("${upload.path}")
    private String uploadPath;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns(
                        "/api/auth/**",
                        "/api/help/assist/**",
                        "/api/help/detail/**",
                        "/api/product/list",
                        "/api/product/detail/**",
                        "/api/product/search",
                        "/api/product/search/suggest",
                        "/api/product/category",
                        "/api/product/comments/**",
                        "/api/seckill/list",
                        "/api/rank/**",
                        "/api/share/list",
                        "/api/placeholder/**"
                );
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("*")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Resolve to absolute path and ensure trailing separator
        java.io.File dir = new java.io.File(uploadPath);
        if (!dir.exists()) dir.mkdirs();
        String absPath = dir.getAbsolutePath();
        if (!absPath.endsWith("/")) absPath += "/";
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + absPath);
    }
}

package com.pointmall;

import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

/**
 * WAR 部署入口 —— 外置 Tomcat 9 通过此类引导 Spring Boot 应用。
 * 同时保留 main 方法，开发阶段仍可直接运行 PointMallApplication。
 */
public class ServletInitializer extends SpringBootServletInitializer {
    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder builder) {
        return builder.sources(PointMallApplication.class);
    }
}

package com.example.diarysystem.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 全局跨域配置：前后端分离下允许前端跨域访问后端接口，
 * 放行 Authorization 请求头用于携带 JWT。
 */

@Configuration //配置类
public class CorsConfig implements WebMvcConfigurer { //全局跨域资源共享（CORS）配置类。允许前端向后端发起跨域请求，不被浏览器策略拦截。
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**") //配置生效的路径
                .allowedOriginPatterns("*") //允许的来源域名
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS") //允许的HTTP请求方法
                .allowedHeaders("*") //允许的请求头
                .allowCredentials(true) //允许携带凭证
                .maxAge(3600); //请求缓存时间
    }
}
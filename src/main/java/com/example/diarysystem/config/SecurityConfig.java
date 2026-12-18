package com.example.diarysystem.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * 关闭 CSRF 和默认登录表单，暂不启用 Security 内置认证，
 * 由自定义 JwtFilter 负责登录认证和用户上下文注入。
 */

@Configuration //配置类
@EnableWebSecurity //Web安全功能
public class SecurityConfig { //基础安全配置。暂时关闭 Spring Security 的默认保护机制

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // 关闭 CSRF
                .csrf(csrf -> csrf.disable())
                // 关闭默认的表单登录
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())
                // 暂时放行所有请求
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().permitAll()
                );
        return http.build();
    }
}
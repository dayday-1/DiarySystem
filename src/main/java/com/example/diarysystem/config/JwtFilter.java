package com.example.diarysystem.config;

import com.example.diarysystem.utils.JwtUtils;
import com.example.diarysystem.utils.UserContext;
import io.jsonwebtoken.Claims;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import java.io.IOException;

@Component // 必须加这个，让 Spring 管理它
public class JwtFilter implements Filter { //认证过滤器

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        String requestURI = request.getRequestURI();

        // 👈 1. 放行登录和注册接口（注意路径里现在有 /api，因为 context-path 是 /api）
        if (requestURI.contains("/user/login") || requestURI.contains("/user/register")) {
            filterChain.doFilter(servletRequest, servletResponse);
            return;
        }

        // 👈 2. 获取 Token
        String token = request.getHeader("Authorization");
        System.out.println("========== Filter 进来了！路径：" + requestURI + "，Token：" + token);

        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7); // 去掉 "Bearer "
            try {
                Claims claims = JwtUtils.parseToken(token);
                Long userId = claims.get("userId", Long.class);

                // 3. 塞入上下文
                UserContext.setUserId(userId);
                System.out.println("========== Filter 成功解析 UserId：" + userId);
            } catch (Exception e) {
                System.out.println("========== Filter Token 解析失败：" + e.getMessage());
            }
        } else {
            System.out.println("========== 没带 Token，或者格式不对");
        }

        filterChain.doFilter(servletRequest, servletResponse); // 放行请求
    }
}
package com.example.diarysystem.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import java.security.Key;
import java.util.Date;

public class JwtUtils { //JWT 工具类
    // 签名密钥（实际项目中应该放在配置文件中，且长度要够）
    private static final Key SECRET_KEY = Keys.hmacShaKeyFor("MyDiarySystemSecretKey2026!@#ABCDEFGH".getBytes());
    // Token 有效期：24小时
    private static final long EXPIRATION_TIME = 24 * 60 * 60 * 1000;

    // 生成 Token
    public static String generateToken(Long userId, String username) {
        return Jwts.builder()
                .setSubject(username)
                .claim("userId", userId) // 把 userId 藏进 Token 里
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(SECRET_KEY)
                .compact();
    }

    // 解析 Token，获取用户信息
    public static Claims parseToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(SECRET_KEY)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
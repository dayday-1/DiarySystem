package com.example.diarysystem.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.security.Key;
import java.util.Date;

/**
 * JWT工具类：生成Token、解析Token
 */

public class JwtUtils { //JWT 工具类
    // 使用 HMAC 算法生成签名密钥
    private static final Key SECRET_KEY = Keys.hmacShaKeyFor("MyDiarySystemSecretKey2026!@#ABCDEFGH".getBytes());
    // Token 有效期：24小时
    private static final long EXPIRATION_TIME = 24 * 60 * 60 * 1000;

    // 生成一个加密的 Token 返回给前端。前端后续请求都会在 Header 中带上这个 Token。
    public static String generateToken(Long userId, String username) {
        return Jwts.builder()
                .setSubject(username) // 将用户名放入 Payload 的 sub 字段
                .claim("userId", userId) // 自定义声明，把 userId 藏进 Token 里
                .setIssuedAt(new Date()) // 签发时间 (iat)
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME)) // 过期时间 (exp)
                .signWith(SECRET_KEY) // 使用密钥签名
                .compact(); // 压缩生成最终的 JWT 字符串
    }

    // 提取前端传来的 Token，验证其合法性并提取出 userId 和 username
    public static Claims parseToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(SECRET_KEY) // 验证签名是否匹配
                .build()
                .parseClaimsJws(token) // 解析并验证 Token
                .getBody();  // 获取 Payload 中的声明信息
    }
}
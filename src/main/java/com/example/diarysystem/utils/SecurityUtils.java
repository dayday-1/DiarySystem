package com.example.diarysystem.utils;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class SecurityUtils { //密码加密工具类
    // BCrypt 是一种加盐的哈希算法，相同的密码每次加密结果都不一样，极其安全
    private static final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    // 加密
    public static String encodePassword(String rawPassword) {
        return encoder.encode(rawPassword);
    }

    // 校验密码
    public static boolean matches(String rawPassword, String encodedPassword) {
        return encoder.matches(rawPassword, encodedPassword);
    }
}
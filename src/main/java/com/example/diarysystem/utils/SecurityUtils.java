package com.example.diarysystem.utils;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 密码加密工具类：
 * 使用 BCrypt 加盐哈希算法对用户密码加密和校验。
 * 相同的明文密码每次加密结果不同，防止彩虹表攻击。
 */

public class SecurityUtils { //密码加密工具类
    // BCrypt 是一种加盐的哈希算法，相同的密码每次加密结果都不一样，极其安全
    // 1. 创建单例的加密器（线程安全）
    private static final  BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    // 加密。将用户输入的明文密码转换为 BCrypt 哈希字符串。
    public static String encodePassword(String rawPassword) {
        return encoder.encode(rawPassword);
    }

    // 校验密码。验证用户登录时输入的明文密码是否与数据库中存储的哈希密码匹配。
    public static boolean matches(String rawPassword, String encodedPassword) {
        return encoder.matches(rawPassword, encodedPassword);
    }
}
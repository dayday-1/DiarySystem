package com.example.diarysystem.utils;

public class UserContext { // “用户上下文”工具类
    // ThreadLocal 保证每个线程（每次请求）拿到的 userId 是互不干扰的
    private static final ThreadLocal<Long> USER_HOLDER = new ThreadLocal<>();

    public static void setUserId(Long userId) {
        USER_HOLDER.set(userId);
    }

    public static Long getUserId() {
        return USER_HOLDER.get();
    }

    public static void clear() {
        USER_HOLDER.remove();
    }
}
package com.example.diarysystem;

import com.example.diarysystem.entity.Diary;
import com.example.diarysystem.service.DiaryService;
import com.example.diarysystem.utils.JwtUtils;
import com.example.diarysystem.utils.SecurityUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 单元测试：
 * 1. 获取日记信息
 * 2. BCrypt 密码加密与校验
 * 3. JWT Token 生成与解析
 */

@SpringBootTest
class DiaryApplicationTests {

    @Autowired
    private DiaryService diaryService;

    @Test
    void testGetById() {
        Diary diary = diaryService.getById(1L);
        System.out.println(diary);
        assertNotNull(diary);
    }

    @Test
    void testPassword() {
        String encoded = SecurityUtils.encodePassword("123456");
        assertTrue(SecurityUtils.matches("123456", encoded));
    }

    @Test
    void testJwt() {
        Long userId = 2L;
        String username = "aaa";

        // 1. 生成 Token
        String token = JwtUtils.generateToken(userId, username);
        System.out.println("生成的Token: " + token);
        assertNotNull(token);

        // 2. 解析 Token
        var claims = JwtUtils.parseToken(token);
        Long parsedUserId = claims.get("userId", Long.class);
        String parsedUsername = claims.getSubject();

        System.out.println("解析出的userId: " + parsedUserId);
        System.out.println("解析出的username: " + parsedUsername);

        // 3. 校验
        assertEquals(userId, parsedUserId);
        assertEquals(username, parsedUsername);
    }
}
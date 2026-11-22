package com.example.diarysystem.config;

import com.example.diarysystem.utils.Result;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

// 全局异常处理类，返回的数据会自动转成 JSON
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 2. 表示捕获所有类型的异常
    @ExceptionHandler(Exception.class)
    public Result<?> handleException(Exception e) {
        // 在控制台打印真实的报错堆栈，方便你自己调试找 Bug（前端看不到）
        e.printStackTrace();

        // 给前端返回统一的、友好的错误提示
        return Result.error("系统繁忙，请稍后再试！");
    }
}
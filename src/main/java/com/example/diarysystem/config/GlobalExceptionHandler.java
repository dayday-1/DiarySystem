package com.example.diarysystem.config;

import com.example.diarysystem.utils.Result;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
* 全局异常处理器。捕获未处理的系统异常，统一返回友好提示，避免前端看到堆栈。
* 单独捕获参数校验异常，返回具体校验信息。
* */

@RestControllerAdvice //全局拦截器。返回的数据会自动序列化成JSON格式
public class  GlobalExceptionHandler { // 全局异常处理类，

    @ExceptionHandler(Exception.class) // 捕获所有类型的异常
    public Result<?> handleException(Exception e) {
        // 在控制台打印真实的报错堆栈，前端看不到
        e.printStackTrace();

        // 给前端返回统一的错误提示
        return Result.error("系统繁忙，请稍后再试！");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<?> handleValidationExceptions(MethodArgumentNotValidException ex) {
        // 获取第一个校验失败的提示信息
        String msg = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(FieldError::getDefaultMessage)
                .orElse("参数校验失败");
        return Result.error(msg);
    }
}
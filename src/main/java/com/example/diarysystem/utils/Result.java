package com.example.diarysystem.utils;

import lombok.Data;

@Data
public class Result<T> { //全局统一响应结果封装类
    private Integer code; // 状态码：200表示成功，500表示失败
    private String message;  // 提示信息
    private T data;  // 泛型数据 (泛型:可以存放任意类型的数据)

    // 1. 成功并携带数据
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMessage("操作成功");
        result.setData(data);
        return result;
    }

    // 2. 成功但不携带数据（重载方法）
    public static <T> Result<T> success() {
        return success(null);
    }

    // 3. 失败并携带错误信息
    public static <T> Result<T> error(String message) {
        Result<T> result = new Result<>();
        result.setCode(500);
        result.setMessage(message);
        return result;
    }
}
package com.example.diarysystem.utils;

import lombok.Data;

@Data
public class Result<T> {
    private Integer code; // 200成功，500失败
    private String message;
    private T data;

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
package com.recipe.recipe_backend.utils;

import lombok.Data;

@Data
public class Result <T>{
    private Integer code; //状态码
    private String message; // 给前端的提示信息
    private T data; //真正的业务数据

    //私有化构造方法，强制使用静态方法
    private Result() {}

    //成功时的快速返回方法
    public static  <T> Result<T> success(T data) {
        Result<T> result = new Result<T>();
        result.setCode(200);
        result.setData(data);
        result.setData(data);
        return result;
    }

    public static  <T> Result<T> success() {
        return success(null);
    }

    //失败时的快速返回方法
    public static  <T> Result<T> error(Integer code, String message) {
        Result<T> result = new Result<T>();
        result.setCode(code);
        result.setMessage(message);
        result.setData(null);
        return result;
    }

}

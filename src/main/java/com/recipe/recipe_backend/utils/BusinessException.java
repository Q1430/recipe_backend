package com.recipe.recipe_backend.utils;

//Java 原生的 RuntimeException 无法携带我们要传递给前端的“错误状态码”，
// 所以我们需要自己定义一个异常类，用来包装我们的错误信息。
public class BusinessException extends RuntimeException {
    private Integer code;

    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }

    public Integer getCode() {
        return code;
    }
}

package com.recipe.recipe_backend.utils;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    /**
     * 专门拦截自定义的业务异常
     */
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException e) {
        //提取异常中的错误码和错误信息，包装成result返回
        return Result.error(e.getCode(), e.getMessage());
    }

    /**
     * 兜底拦截：捕获其他所有未预料到的系统异常 (如空指针、数据库连接失败等)
     */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e) {
        // 打印错误日志，方便后端排查问题
        e.printStackTrace();
        // 给前端返回一个友好的模糊提示，而不是把一长串服务器错误代码抛出去
        return Result.error(500, "系统繁忙，请稍后重试");
    }
}

package com.drone.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import java.util.stream.Collectors;

/**
 * 全局异常处理器
 * 统一处理应用中抛出的各类异常，返回友好的错误信息给前端
 *
 * @RestControllerAdvice: 作用于所有 @RestController
 * 捕获异常后自动转换为统一的 JSON 响应格式
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 日志记录器，用于记录异常信息
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 处理 @Valid 参数校验失败异常
     * 当 Controller 方法参数带有 @Valid 注解且校验失败时触发
     *
     * @param e 校验异常对象
     * @return 错误响应（状态码 400）
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)  // 返回 400 状态码
    public Result<?> handleValidationException(MethodArgumentNotValidException e) {
        // 提取所有字段的错误信息，用逗号连接
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));
        // 记录警告日志
        log.warn("参数校验失败: {}", message);
        // 返回错误响应
        return Result.error(400, message);
    }

    /**
     * 处理约束违反异常
     * 当使用 @Validated 注解进行参数校验失败时触发
     *
     * @param e 约束违反异常对象
     * @return 错误响应（状态码 400）
     */
    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<?> handleConstraintViolationException(ConstraintViolationException e) {
        String message = e.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining(", "));
        log.warn("参数校验失败: {}", message);
        return Result.error(400, message);
    }

    /**
     * 处理参数绑定异常
     * 当请求参数绑定到方法参数失败时触发
     *
     * @param e 绑定异常对象
     * @return 错误响应（状态码 400）
     */
    @ExceptionHandler(BindException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<?> handleBindException(BindException e) {
        String message = e.getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));
        log.warn("参数绑定失败: {}", message);
        return Result.error(400, message);
    }

    /**
     * 处理非法参数异常
     * 当代码中抛出 IllegalArgumentException 时触发
     *
     * @param e 非法参数异常
     * @return 错误响应（状态码 400）
     */
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<?> handleIllegalArgumentException(IllegalArgumentException e) {
        log.warn("非法参数: {}", e.getMessage());
        return Result.error(400, e.getMessage());
    }

    /**
     * 处理运行时异常
     * 捕获所有未明确处理的运行时异常
     *
     * @param e 运行时异常
     * @return 错误响应（状态码 500）
     */
    @ExceptionHandler(RuntimeException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)  // 返回 500 状态码
    public Result<?> handleRuntimeException(RuntimeException e) {
        // 记录完整异常堆栈
        log.error("运行时异常: ", e);
        return Result.error(500, e.getMessage());
    }

    /**
     * 处理所有未捕获的异常
     * 作为最后的异常处理防线
     *
     * @param e 通用异常
     * @return 错误响应（状态码 500）
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<?> handleException(Exception e) {
        log.error("系统异常: ", e);
        return Result.error(500, "系统内部错误，请联系管理员");
    }
}
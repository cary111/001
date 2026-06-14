package com.drone.common;

/**
 * 统一响应结果封装类
 * 用于封装所有 API 返回的数据格式，便于前端统一处理
 * @param <T> 响应数据类型（泛型）
 */
public class Result<T> {
    /** 状态码：200 成功，500 错误 */
    private int code;
    /** 提示消息 */
    private String message;
    /** 响应数据 */
    private T data;

    /**
     * 私有构造函数，外部通过静态方法创建实例
     * @param code 状态码
     * @param message 提示消息
     * @param data 响应数据
     */
    private Result(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    /**
     * 创建成功响应（带数据）
     * @param data 响应数据
     * @return 成功响应对象
     */
    public static <T> Result<T> success(T data) {
        return new Result<>(200, "操作成功", data);
    }

    /**
     * 创建成功响应（不带数据）
     * @return 成功响应对象
     */
    public static <T> Result<T> success() {
        return new Result<>(200, "操作成功", null);
    }

    /**
     * 创建错误响应（指定状态码）
     * @param code 错误状态码
     * @param message 错误消息
     * @return 错误响应对象
     */
    public static <T> Result<T> error(int code, String message) {
        return new Result<>(code, message, null);
    }

    /**
     * 创建错误响应（默认500状态码）
     * @param message 错误消息
     * @return 错误响应对象
     */
    public static <T> Result<T> error(String message) {
        return new Result<>(500, message, null);
    }

    // ==================== Getters and Setters ====================
    public int getCode() { return code; }
    public void setCode(int code) { this.code = code; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public T getData() { return data; }
    public void setData(T data) { this.data = data; }
}
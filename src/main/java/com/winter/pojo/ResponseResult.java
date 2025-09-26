package com.winter.pojo;

public class ResponseResult<T> {
    private int code; // 状态码
    private String message; // 消息
    private T data; // 数据

    // 构造方法
    public ResponseResult() {
    }

    public ResponseResult(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    // Getters 和 Setters
    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    // 静态方法：成功返回
    public static <T> ResponseResult<T> success(T data) {
        return new ResponseResult<>(200, "操作成功", data);
    }

    // 静态方法：失败返回
    public static <T> ResponseResult<T> fail(int code, String message) {
        return new ResponseResult<>(code, message, null);
    }

    // 静态方法：失败返回（默认状态码 400）
    public static <T> ResponseResult<T> fail(String message) {
        return new ResponseResult<>(400, message, null);
    }
}
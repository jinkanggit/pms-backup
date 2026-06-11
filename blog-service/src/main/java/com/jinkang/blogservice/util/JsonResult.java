package com.jinkang.blogservice.util;

import java.io.Serializable;

/**
 * JSON响应结果封装类
 * 统一API响应格式，包含状态码、消息和数据
 * author: Jinking
 */
public class JsonResult<T> implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 成功状态码
     */
    public static final int SUCCESS = 200;

    /**
     * 失败状态码
     */
    public static final int error = 500;

    /**
     * 响应状态码
     */
    private int code;

    /**
     * 响应消息
     */
    private String msg;

    /**
     * 响应数据
     */
    private T data;

    /**
     * 成功响应（无数据）
     *
     * @return JsonResult实例
     */
    public static <T> JsonResult<T> success() {
        return jsonResult(null, SUCCESS, "操作成功");
    }

    /**
     * 成功响应（带数据）
     *
     * @param data 响应数据
     * @return JsonResult实例
     */
    public static <T> JsonResult<T> success(T data) {
        return jsonResult(data, SUCCESS, "操作成功");
    }

    /**
     * 失败响应（默认消息）
     *
     * @return JsonResult实例
     */
    public static <T> JsonResult<T> error() {
        return jsonResult(null, error, "操作失败");
    }

    /**
     * 失败响应（自定义消息）
     *
     * @param msg 错误消息
     * @return JsonResult实例
     */
    public static <T> JsonResult<T> error(String msg) {
        return jsonResult(null, error, msg);
    }

    /**
     * 失败响应（带数据）
     *
     * @param data 响应数据
     * @return JsonResult实例
     */
    public static <T> JsonResult<T> error(T data) {
        return jsonResult(data, error, "操作失败");
    }

    /**
     * 构建JsonResult实例
     *
     * @param data 数据
     * @param code 状态码
     * @param msg  消息
     * @return JsonResult实例
     */
    private static <T> JsonResult<T> jsonResult(T data, int code, String msg) {
        JsonResult<T> result = new JsonResult<>();
        result.setCode(code);
        result.setData(data);
        result.setMsg(msg);
        return result;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}

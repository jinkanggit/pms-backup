package com.jinkang.blogservice.enumerate;

/**
 * 错误码枚举类
 * 定义系统中使用的错误码和对应的错误信息
 * author: Jinking
 */
public enum ErrorCodeEnum {

    /**
     * 成功
     */
    SUCCESS("成功", 200),

    /**
     * 未登录
     */
    NOT_LOGIN("未登陆", 100),

    /**
     * 未定义错误
     */
    ERROR_CODE("未定义错误", 101),

    /**
     * 用户不存在
     */
    USER_NOT_EXIST("用户不存在", 102);

    /**
     * 错误码
     */
    private int code;

    /**
     * 错误信息
     */
    private String msg;

    ErrorCodeEnum(String msg, int code) {
        this.msg = msg;
        this.code = code;
    }
}

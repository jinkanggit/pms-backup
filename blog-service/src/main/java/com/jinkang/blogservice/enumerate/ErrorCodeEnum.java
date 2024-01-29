package com.jinkang.blogservice.enumerate;

public enum ErrorCodeEnum {

    SUCCESS("成功", 200),
    NOT_LOGIN("未登陆", 100),
    ERROR_CODE("未定义错误", 101),

    USER_NOT_EXIST("用户不存在", 102);

    private int code;
    private String msg;

    ErrorCodeEnum(String msg, int code) {
        this.msg = msg;
        this.code = code;
    }

}

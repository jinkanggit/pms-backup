package com.jinkang.blogservice.model;

import lombok.Data;

/**
 * 登录请求模型
 * 用于接收用户登录请求参数
 * @author Jinking
 * @create 2024-01-13
 */
@Data
public class LoginModel {

    /**
     * 用户名
     */
    private String userName;

    /**
     * 密码
     */
    private String passWord;
}

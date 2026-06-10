package com.jinkang.blogservice.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Column;
import javax.persistence.Entity;
import java.util.Date;

/**
 * author: jinking
 * create: 2023-01-07
 */
@EqualsAndHashCode(callSuper = true)
@Entity(name = "person_user")
@Data
public class User extends IDEntity {

    /**
     * 用户名
     */
    @Column(name = "username")
    private String userName;

    /**
     * 密码
     */
    @Column(name = "password")
    private String passWord;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 上次登录时间
     */
    @Column(name = "last_login_time")
    private Date lastLoginTime;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 设备Token (用于应用推送)
     */
    @Column(name = "device_token")
    private String deviceToken;

    /**
     * 头像URL
     */
    private String avatar;

    /**
     * 用户角色
     */
    private String role;

}

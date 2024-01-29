package com.jinkang.blogservice.entity;

import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

/**
 * @author: KingKang
 * @create: 2022-04-05
 **/
@Data
@Entity
@Table(name = "person_login_log")
public class LoginOperationLog extends IDEntity {

    /**
     * 登录账号
     */
    @Column(name = "login_name")
    private String loginName;

    /**
     * 登录IP地址
     */
    @Column(name = "ip_address")
    private String ipAddress;

    /**
     * 登录地点
     */
    @Column(name = "login_location")
    private String loginLocation;

    /**
     * 浏览器类型
     */
    @Column(name = "browser_type")
    private String browserType;

    /**
     * 操作系统
     */
    private String os;

    /**
     * 登录状态，默认0, 0-成功, 1-失败
     */
    @Column(name = "login_status")
    private Integer loginStatus;
}


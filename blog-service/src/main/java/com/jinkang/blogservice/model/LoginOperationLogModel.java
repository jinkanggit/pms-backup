package com.jinkang.blogservice.model;

import com.jinkang.blogservice.entity.IDEntity;
import lombok.Data;
 
@Data
public class LoginOperationLogModel extends IDEntity {

    /**
     * 登录账号
     */
    private String loginName;

    /**
     * 登录IP地址
     */
    private String ipAddress;

    /**
     * 登录地点
     */
    private String loginLocation;

    /**
     * 浏览器类型
     */
    private String browserType;

    /**
     * 操作系统
     */
    private String os;

    /**
     * 登录状态，默认0, 0-成功, 1-失败
     */
    private Integer loginStatus;
}


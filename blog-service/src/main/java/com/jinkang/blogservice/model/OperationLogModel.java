package com.jinkang.blogservice.model;

import com.jinkang.blogservice.entity.IDEntity;
import lombok.Data;

/**
 * @author: Jinking
 * @create: 2024-01-14
 **/

@Data
public class OperationLogModel extends IDEntity {

    /**
     * ip地址
     */
    private String operationIp;

    /**
     * ip来源
     */
    private String operaLocation;

    /**
     * 操作方法名
     */
    private String methods;

    /**
     * 请求参数
     */
    private String args;

    /**
     * 操作人
     */
    private String operationName;

    /**
     * 操作类型
     */
    private String operationType;

    /**
     * 返回结果
     */
    private String returnValue;


}
package com.jinkang.blogservice.entity;

import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

/**
 * @author: Jinking
 * @create: 2024-01-14
 **/

@Data
@Entity
@Table(name = "person_operation_log")
public class OperationLog extends IDEntity {

    /**
     * ip地址
     */
    @Column(name = "operation_ip")
    private String operationIp;

    /**
     * ip来源
     */
    @Column(name = "opera_location")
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
    @Column(name = "operation_name")
    private String operationName;

    /**
     * 操作类型
     */
    @Column(name = "operation_type")
    private String operationType;

    /**
     * 返回结果
     */
    @Column(name = "return_value")
    private String returnValue;


}
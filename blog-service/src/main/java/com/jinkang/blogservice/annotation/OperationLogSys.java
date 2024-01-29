package com.jinkang.blogservice.annotation;


import java.lang.annotation.*;

/**
 * 操作日志注解
 *
 * @author Jinking
 * @date 2024-01-14
 */

@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface OperationLogSys {

    /**
     * 日志描述
     *
     * @return
     */
    String desc() default "";

    /**
     * 日志操作类型
     *
     * @return
     */
    OperationType operationType() default OperationType.SYSTEM;
}

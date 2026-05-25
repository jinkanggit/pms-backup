package com.jinkang.blogservice.entity;

import lombok.Data;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import javax.persistence.*;


/**
 * Created by jinking on 2024-01-08
 */
@Data
@MappedSuperclass
// 不加此注解的话@CreatedDate,@LastModifiedDate不起作用, 表示监听这个类 AuditingEntityListener.class是自带的默认监听类
@EntityListeners(AuditingEntityListener.class)
// @DynamicInsert,@DynamicUpdate只插入更新已更改字段
@DynamicInsert
@DynamicUpdate
public abstract class IDEntity extends AuditingEntity {

    /**
     * 主键
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
}

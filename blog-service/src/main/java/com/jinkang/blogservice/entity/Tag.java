package com.jinkang.blogservice.entity;

import lombok.*;

import javax.persistence.Column;
import javax.persistence.Entity;

/**
 * 博客标签
 * author: Jinking
 * create: 2024-01-09
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity(name = "person_tag")
public class Tag extends IDEntity {

    /**
     * 标签名称
     */
    @Column(name = "tag_name")
    private String tagName;

}


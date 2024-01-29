package com.jinkang.blogservice.enumerate;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ArticleArtStatusEnum {
    /**
     * 发布
     */
    PUBLISH("发布"),
    /**
     * 仅我可见
     */
    ONLYME("仅我可见"),
    /**
     * 草稿
     */
    DRAFT("草稿");


    /**
     * 描述
     */
    private final String desc;
}


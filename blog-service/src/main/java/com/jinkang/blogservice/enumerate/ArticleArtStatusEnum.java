package com.jinkang.blogservice.enumerate;

import lombok.Getter;

@Getter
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

    ArticleArtStatusEnum(String desc) {
        this.desc = desc;
    }
}


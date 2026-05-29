package com.jinkang.blogservice.model;

import lombok.Data;

@Data
public class BookmarkSettingModel {

    private Integer id;

    private String configKey;

    private String configValue;

    private String description;
}

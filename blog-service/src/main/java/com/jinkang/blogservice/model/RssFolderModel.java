package com.jinkang.blogservice.model;

import lombok.Data;

import java.util.List;

/**
 * RSS文件夹VO（支持树形结构）
 */
@Data
public class RssFolderModel {

    private Integer id;
    private String name;
    private Integer parentId;
    private Integer sortOrder;
    private Integer sourceCount;
    private String createTime;
    private String updateTime;
    private List<RssFolderModel> children;
}

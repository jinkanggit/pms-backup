package com.jinkang.blogservice.model;

import com.jinkang.blogservice.entity.AuditingEntity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 笔记模型
 * 用于笔记的创建、更新和查询
 * author: Jinking
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NoteModel extends AuditingEntity {

    /**
     * 笔记ID
     */
    private Integer noteId;

    /**
     * 用户ID
     */
    private Integer userId;

    /**
     * 笔记标题
     */
    private String title;

    /**
     * 笔记内容（Markdown格式）
     */
    private String content;

    /**
     * 笔记内容（HTML格式）
     */
    private String contentHtml;

    /**
     * 是否置顶
     */
    private Boolean isPinned;

    /**
     * 所属文件夹ID
     */
    private Integer folderId;

    /**
     * 所属文件夹名称
     */
    private String folderName;

    /**
     * 排序顺序
     */
    private Integer sortOrder;
}

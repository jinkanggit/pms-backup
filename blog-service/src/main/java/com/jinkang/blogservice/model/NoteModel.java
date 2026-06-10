package com.jinkang.blogservice.model;

import com.jinkang.blogservice.entity.AuditingEntity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NoteModel extends AuditingEntity {

    private Integer noteId;

    private Integer userId;

    private String title;

    private String content;

    private String contentHtml;

    private Boolean isPinned;

    private Integer folderId;

    private String folderName;

    private Integer sortOrder;
}

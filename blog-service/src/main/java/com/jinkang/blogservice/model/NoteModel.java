package com.jinkang.blogservice.model;

import com.jinkang.blogservice.entity.AuditingEntity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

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

    private Integer categoryId;

    private String categoryName;

    private String summary;

    private Boolean isPinned;

    private List<Integer> tagIdList;

    private List<String> tagNameList;

    private List<Integer> linkedEventIds;
}

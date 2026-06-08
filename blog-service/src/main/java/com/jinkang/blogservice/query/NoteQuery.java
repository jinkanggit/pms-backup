package com.jinkang.blogservice.query;

import com.jinkang.blogservice.config.page.PageBase;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NoteQuery extends PageBase {

    private Integer userId;

    private String keyword;

    private Integer categoryId;

    private Integer tagId;

    private Boolean isPinned;
}

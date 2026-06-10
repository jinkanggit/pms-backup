package com.jinkang.blogservice.dto;

import lombok.Data;

import java.util.List;

@Data
public class NoteTreeDTO {

    private Integer id;

    private String label;

    private Integer parentId;

    private String type; // "folder" or "note"

    private Integer sortOrder;

    private List<NoteTreeDTO> children;

    public NoteTreeDTO() {
    }

    public NoteTreeDTO(Integer id, String label, Integer parentId, String type, Integer sortOrder) {
        this.id = id;
        this.label = label;
        this.parentId = parentId;
        this.type = type;
        this.sortOrder = sortOrder;
    }
}

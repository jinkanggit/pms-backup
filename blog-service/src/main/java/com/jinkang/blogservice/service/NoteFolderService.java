package com.jinkang.blogservice.service;

import com.jinkang.blogservice.dto.NoteTreeDTO;

import java.util.List;

public interface NoteFolderService {

    List<NoteTreeDTO> getNoteTree(Integer userId);

    NoteTreeDTO createFolder(Integer userId, String folderName, Integer parentId);

    NoteTreeDTO updateFolder(Integer folderId, String folderName);

    void deleteFolder(Integer folderId);
}

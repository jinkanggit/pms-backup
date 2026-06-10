package com.jinkang.blogservice.service.Impl;

import com.jinkang.blogservice.dto.NoteTreeDTO;
import com.jinkang.blogservice.entity.Note;
import com.jinkang.blogservice.entity.NoteFolder;
import com.jinkang.blogservice.repository.NoteFolderRepository;
import com.jinkang.blogservice.repository.NoteRepository;
import com.jinkang.blogservice.service.NoteFolderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class NoteFolderServiceImpl implements NoteFolderService {

    @Resource
    private NoteFolderRepository noteFolderRepository;

    @Resource
    private NoteRepository noteRepository;

    @Override
    public List<NoteTreeDTO> getNoteTree(Integer userId) {
        // 获取所有文件夹
        List<NoteFolder> allFolders = noteFolderRepository.findByUserIdOrderBySortOrder(userId);
        // 获取所有未删除的笔记
        List<Note> allNotes = noteRepository.findByUserIdAndIsDeletedFalseOrderBySortOrderAscUpdateTimeDesc(userId);

        // 构建根节点列表
        List<NoteTreeDTO> tree = new ArrayList<>();

        // 添加根目录下的文件夹
        for (NoteFolder folder : allFolders) {
            if (folder.getParentId() == null || folder.getParentId() == 0) {
                NoteTreeDTO node = new NoteTreeDTO(folder.getId(), folder.getFolderName(), 0, "folder", folder.getSortOrder());
                node.setChildren(buildChildren(folder.getId(), allFolders, allNotes));
                tree.add(node);
            }
        }

        // 添加根目录下的笔记
        for (Note note : allNotes) {
            if (note.getFolderId() == null || note.getFolderId() == 0) {
                tree.add(new NoteTreeDTO(note.getId(), note.getTitle() != null ? note.getTitle() : "无标题", 0, "note", note.getSortOrder()));
            }
        }

        return tree;
    }

    private List<NoteTreeDTO> buildChildren(Integer parentId, List<NoteFolder> allFolders, List<Note> allNotes) {
        List<NoteTreeDTO> children = new ArrayList<>();

        // 子文件夹
        for (NoteFolder folder : allFolders) {
            if (parentId.equals(folder.getParentId())) {
                NoteTreeDTO node = new NoteTreeDTO(folder.getId(), folder.getFolderName(), parentId, "folder", folder.getSortOrder());
                node.setChildren(buildChildren(folder.getId(), allFolders, allNotes));
                children.add(node);
            }
        }

        // 文件夹下的笔记
        for (Note note : allNotes) {
            if (parentId.equals(note.getFolderId())) {
                children.add(new NoteTreeDTO(note.getId(), note.getTitle() != null ? note.getTitle() : "无标题", parentId, "note", note.getSortOrder()));
            }
        }

        return children;
    }

    @Override
    @Transactional
    public NoteTreeDTO createFolder(Integer userId, String folderName, Integer parentId) {
        NoteFolder folder = new NoteFolder();
        folder.setUserId(userId);
        folder.setFolderName(folderName);
        folder.setParentId(parentId != null ? parentId : 0);
        folder.setSortOrder(0);
        folder = noteFolderRepository.save(folder);
        return new NoteTreeDTO(folder.getId(), folder.getFolderName(), folder.getParentId(), "folder", folder.getSortOrder());
    }

    @Override
    @Transactional
    public NoteTreeDTO updateFolder(Integer folderId, String folderName) {
        NoteFolder folder = noteFolderRepository.findById(folderId).orElse(null);
        if (folder == null) return null;
        folder.setFolderName(folderName);
        folder = noteFolderRepository.save(folder);
        return new NoteTreeDTO(folder.getId(), folder.getFolderName(), folder.getParentId(), "folder", folder.getSortOrder());
    }

    @Override
    @Transactional
    public void deleteFolder(Integer folderId) {
        // 将文件夹下的笔记移至根目录
        List<Note> notes = noteRepository.findByFolderId(folderId);
        for (Note note : notes) {
            note.setFolderId(0);
            noteRepository.save(note);
        }
        // 将子文件夹移至根目录
        List<NoteFolder> subFolders = noteFolderRepository.findByParentId(folderId);
        for (NoteFolder sub : subFolders) {
            sub.setParentId(0);
            noteFolderRepository.save(sub);
        }
        // 删除文件夹
        noteFolderRepository.deleteById(folderId);
    }
}

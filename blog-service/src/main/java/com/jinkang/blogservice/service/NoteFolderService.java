package com.jinkang.blogservice.service;

import com.jinkang.blogservice.dto.NoteTreeDTO;

import java.util.List;

/**
 * 笔记文件夹服务接口
 * 提供笔记文件夹的CRUD操作及树形结构查询
 * author: Jinking
 */
public interface NoteFolderService {

    /**
     * 获取用户的笔记树形结构
     *
     * @param userId 用户ID
     * @return 树形结构数据
     */
    List<NoteTreeDTO> getNoteTree(Integer userId);

    /**
     * 创建新文件夹
     *
     * @param userId     用户ID
     * @param folderName 文件夹名称
     * @param parentId   父文件夹ID（0表示根目录）
     * @return 创建的文件夹信息
     */
    NoteTreeDTO createFolder(Integer userId, String folderName, Integer parentId);

    /**
     * 更新文件夹名称
     *
     * @param folderId   文件夹ID
     * @param folderName 新文件夹名称
     * @return 更新后的文件夹信息
     */
    NoteTreeDTO updateFolder(Integer folderId, String folderName);

    /**
     * 删除文件夹
     *
     * @param folderId 文件夹ID
     */
    void deleteFolder(Integer folderId);
}

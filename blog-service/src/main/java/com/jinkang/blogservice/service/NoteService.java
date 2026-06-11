package com.jinkang.blogservice.service;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.model.NoteModel;
import com.jinkang.blogservice.query.NoteQuery;

/**
 * 笔记服务接口
 * 提供笔记的创建、查询、更新、删除等操作
 * author: Jinking
 */
public interface NoteService {

    /**
     * 分页查询笔记列表
     *
     * @param query 查询条件
     * @return 分页结果
     */
    PageResult<NoteModel> getNotePage(NoteQuery query);

    /**
     * 根据ID获取笔记详情
     *
     * @param id 笔记ID
     * @return 笔记模型
     */
    NoteModel getNoteById(Integer id);

    /**
     * 创建新笔记
     *
     * @param model 笔记模型
     * @return 创建的笔记模型
     */
    NoteModel createNote(NoteModel model);

    /**
     * 更新笔记
     *
     * @param model 笔记模型
     * @return 更新后的笔记模型
     */
    NoteModel updateNote(NoteModel model);

    /**
     * 删除笔记
     *
     * @param id 笔记ID
     */
    void deleteNote(Integer id);

    /**
     * 将笔记转换为文章
     *
     * @param noteId 笔记ID
     * @return 转换后的笔记模型
     */
    NoteModel convertToArticle(Integer noteId);

    /**
     * 移动笔记到指定文件夹
     *
     * @param noteId   笔记ID
     * @param folderId 目标文件夹ID
     */
    void moveNote(Integer noteId, Integer folderId);

    /**
     * 对笔记进行排序
     *
     * @param noteIds 笔记ID列表（按排序顺序排列）
     */
    void sortNotes(java.util.List<Integer> noteIds);
}

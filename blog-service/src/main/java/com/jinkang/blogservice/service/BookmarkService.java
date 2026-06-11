package com.jinkang.blogservice.service;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.model.BookmarkModel;
import com.jinkang.blogservice.model.BookmarkVersionModel;
import com.jinkang.blogservice.query.BookmarkQuery;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 书签服务接口
 * 提供书签的导入、查询、创建、更新、删除等操作
 * author: Jinking
 */
public interface BookmarkService {

    /**
     * 导入书签文件
     *
     * @param file 书签文件（支持HTML、JSON等格式）
     * @return 导入版本信息
     */
    BookmarkVersionModel importBookmarks(MultipartFile file);

    /**
     * 分页查询书签列表
     *
     * @param query    查询条件
     * @param pageNum  页码
     * @param pageSize 每页大小
     * @return 分页结果
     */
    PageResult<BookmarkModel> getBookmarkPage(BookmarkQuery query, int pageNum, int pageSize);

    /**
     * 根据ID获取书签详情
     *
     * @param id 书签ID
     * @return 书签模型
     */
    BookmarkModel getBookmarkById(Integer id);

    /**
     * 更新书签信息
     *
     * @param query 更新参数
     * @return 更新后的书签模型
     */
    BookmarkModel updateBookmark(BookmarkQuery query);

    /**
     * 创建新书签
     *
     * @param query 创建参数
     * @return 创建的书签模型
     */
    BookmarkModel createBookmark(BookmarkQuery query);

    /**
     * 删除书签
     *
     * @param id 书签ID
     */
    void deleteBookmark(Integer id);

    /**
     * 检查书签可用性（验证URL是否可达）
     *
     * @param id 书签ID
     */
    void checkBookmarkAvailability(Integer id);

    /**
     * 获取所有标签列表
     *
     * @return 标签列表
     */
    List<String> getAllTags();

    /**
     * 获取所有文件夹路径
     *
     * @return 文件夹路径列表
     */
    List<String> getAllFolderPaths();

    /**
     * 根据版本ID获取版本详情
     *
     * @param versionId 版本ID
     * @return 版本信息
     */
    BookmarkVersionModel getVersionById(Integer versionId);

    /**
     * 分页查询版本列表
     *
     * @param pageNum  页码
     * @param pageSize 每页大小
     * @return 分页结果
     */
    PageResult<BookmarkVersionModel> getVersionPage(int pageNum, int pageSize);

    /**
     * 导出书签
     *
     * @param query    查询条件
     * @param response HTTP响应对象（用于输出文件）
     */
    void exportBookmarks(BookmarkQuery query, HttpServletResponse response);
}

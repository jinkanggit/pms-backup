package com.jinkang.blogservice.service;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.model.BookmarkModel;
import com.jinkang.blogservice.model.BookmarkVersionModel;
import com.jinkang.blogservice.query.BookmarkQuery;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

public interface BookmarkService {

    BookmarkVersionModel importBookmarks(MultipartFile file);

    PageResult<BookmarkModel> getBookmarkPage(BookmarkQuery query, int pageNum, int pageSize);

    BookmarkModel getBookmarkById(Integer id);

    BookmarkModel updateBookmark(BookmarkQuery query);

    BookmarkModel createBookmark(BookmarkQuery query);

    void deleteBookmark(Integer id);

    void checkBookmarkAvailability(Integer id);

    List<String> getAllTags();

    List<String> getAllFolderPaths();

    BookmarkVersionModel getVersionById(Integer versionId);

    PageResult<BookmarkVersionModel> getVersionPage(int pageNum, int pageSize);

    void exportBookmarks(BookmarkQuery query, HttpServletResponse response);
}

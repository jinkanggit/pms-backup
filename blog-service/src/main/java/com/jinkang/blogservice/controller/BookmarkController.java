package com.jinkang.blogservice.controller;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.model.BookmarkModel;
import com.jinkang.blogservice.model.BookmarkVersionModel;
import com.jinkang.blogservice.query.BookmarkQuery;
import com.jinkang.blogservice.query.PageRequestApi;
import com.jinkang.blogservice.service.BookmarkCheckService;
import com.jinkang.blogservice.service.BookmarkService;
import com.jinkang.blogservice.util.JsonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;

@Api(tags = "书签管理")
@RestController
@RequestMapping("/bookmark")
public class BookmarkController {

    @Resource
    private BookmarkService bookmarkService;

    @Resource
    private BookmarkCheckService bookmarkCheckService;

    @Resource
    private com.jinkang.blogservice.service.AiAnalysisService aiAnalysisService;

    @ApiOperation(value = "导入书签文件")
    @PostMapping("/import")
    public JsonResult<Object> importBookmarks(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return JsonResult.error("文件不能为空");
        }
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.toLowerCase().endsWith(".html")) {
            return JsonResult.error("仅支持HTML格式的书签文件");
        }
        return JsonResult.success(bookmarkService.importBookmarks(file));
    }

    @ApiOperation(value = "书签列表")
    @PostMapping("/list")
    public JsonResult<Object> listPage(@RequestBody @Valid PageRequestApi<BookmarkQuery> request) {
        BookmarkQuery query = request.getBody() != null ? request.getBody() : new BookmarkQuery();
        int pageNum = request.getPage() != null ? request.getPage() : 1;
        int pageSize = request.getSize() != null ? request.getSize() : 10;
        PageResult<BookmarkModel> result = bookmarkService.getBookmarkPage(query, pageNum, pageSize);
        return JsonResult.success(result);
    }

    @ApiOperation(value = "获取书签详情")
    @PostMapping("/get")
    public JsonResult<Object> getBookmark(@RequestParam Integer id) {
        BookmarkModel bookmark = bookmarkService.getBookmarkById(id);
        if (bookmark == null) {
            return JsonResult.error("书签不存在");
        }
        return JsonResult.success(bookmark);
    }

    @ApiOperation(value = "更新书签")
    @PostMapping("/update")
    public JsonResult<Object> updateBookmark(@RequestBody @Valid BookmarkQuery query) {
        if (query.getId() == null) {
            return JsonResult.error("书签ID不能为空");
        }
        return JsonResult.success(bookmarkService.updateBookmark(query));
    }

    @ApiOperation(value = "新增书签")
    @PostMapping("/create")
    public JsonResult<Object> createBookmark(@RequestBody @Valid BookmarkQuery query) {
        try {
            return JsonResult.success(bookmarkService.createBookmark(query));
        } catch (Exception e) {
            return JsonResult.error(e.getMessage());
        }
    }

    @ApiOperation(value = "删除书签")
    @PostMapping("/delete")
    public JsonResult<Object> deleteBookmark(@RequestParam Integer id) {
        bookmarkService.deleteBookmark(id);
        return JsonResult.success();
    }

    @ApiOperation(value = "手动检测书签可用性")
    @PostMapping("/check")
    public JsonResult<Object> checkBookmark(@RequestParam Integer id) {
        try {
            bookmarkCheckService.checkBookmarkById(id);
            return JsonResult.success();
        } catch (Exception e) {
            return JsonResult.error("检测失败: " + e.getMessage());
        }
    }

    @ApiOperation(value = "获取所有标签")
    @GetMapping("/tags")
    public JsonResult<Object> getAllTags() {
        return JsonResult.success(bookmarkService.getAllTags());
    }

    @ApiOperation(value = "获取所有文件夹路径")
    @GetMapping("/folders")
    public JsonResult<Object> getAllFolders() {
        return JsonResult.success(bookmarkService.getAllFolderPaths());
    }

    @ApiOperation(value = "获取版本列表")
    @PostMapping("/version/list")
    public JsonResult<Object> versionList(@RequestBody PageRequestApi<Void> request) {
        int pageNum = request.getPage() != null ? request.getPage() : 1;
        int pageSize = request.getSize() != null ? request.getSize() : 10;
        PageResult<BookmarkVersionModel> result = bookmarkService.getVersionPage(pageNum, pageSize);
        return JsonResult.success(result);
    }

    @ApiOperation(value = "获取版本详情")
    @PostMapping("/version/get")
    public JsonResult<Object> getVersion(@RequestParam Integer id) {
        BookmarkVersionModel version = bookmarkService.getVersionById(id);
        if (version == null) {
            return JsonResult.error("版本不存在");
        }
        return JsonResult.success(version);
    }

    @ApiOperation(value = "导出书签为HTML文件")
    @PostMapping("/export")
    public void exportBookmarks(@RequestBody(required = false) BookmarkQuery query, HttpServletResponse response) {
        bookmarkService.exportBookmarks(query, response);
    }

    @ApiOperation(value = "批量检测书签可用性")
    @PostMapping("/batchCheck")
    public JsonResult<Object> batchCheckBookmarks() {
        try {
            bookmarkCheckService.batchCheckAllBookmarks();
            return JsonResult.success();
        } catch (Exception e) {
            return JsonResult.error("批量检测失败: " + e.getMessage());
        }
    }

    @ApiOperation(value = "获取AI分析进度")
    @GetMapping("/progress/ai")
    public JsonResult<Object> getAiProgress() {
        return JsonResult.success(aiAnalysisService.getAiProgress());
    }

    @ApiOperation(value = "获取检测进度")
    @GetMapping("/progress/check")
    public JsonResult<Object> getCheckProgress() {
        return JsonResult.success(bookmarkCheckService.getCheckProgress());
    }
}

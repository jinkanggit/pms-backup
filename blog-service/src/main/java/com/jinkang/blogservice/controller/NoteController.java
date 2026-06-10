package com.jinkang.blogservice.controller;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.dto.NoteTreeDTO;
import com.jinkang.blogservice.model.NoteModel;
import com.jinkang.blogservice.query.NoteQuery;
import com.jinkang.blogservice.query.PageRequestApi;
import com.jinkang.blogservice.entity.User;
import com.jinkang.blogservice.service.NoteFolderService;
import com.jinkang.blogservice.service.NoteService;
import com.jinkang.blogservice.service.UserService;
import com.jinkang.blogservice.util.JsonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@Api(tags = "笔记管理")
@Slf4j
@RestController
@RequestMapping("/note")
public class NoteController {

    @Resource
    private NoteService noteService;

    @Resource
    private NoteFolderService noteFolderService;

    @Resource
    private UserService userService;

    private Integer getCurrentUserId() {
        String userName = (String) SecurityUtils.getSubject().getPrincipal();
        if (userName != null) {
            User user = userService.getUserByUserName(userName);
            if (user != null) return user.getId();
        }
        return null;
    }

    @ApiOperation(value = "笔记列表")
    @PostMapping("/list")
    public JsonResult<Object> listPage(@RequestBody PageRequestApi<NoteQuery> request) {
        NoteQuery query = request.getBody();
        if (query == null) {
            query = new NoteQuery();
        }
        if (request.getPage() != null) {
            query.setPage(request.getPage());
        }
        if (request.getSize() != null) {
            query.setSize(request.getSize());
        }
        PageResult<NoteModel> result = noteService.getNotePage(query);
        return JsonResult.success(result);
    }

    @ApiOperation(value = "获取笔记详情")
    @GetMapping("/{id}")
    public JsonResult<Object> getById(@PathVariable Integer id) {
        NoteModel model = noteService.getNoteById(id);
        if (model == null) {
            return JsonResult.error("笔记不存在");
        }
        return JsonResult.success(model);
    }

    @ApiOperation(value = "创建笔记")
    @PostMapping("/create")
    public JsonResult<Object> create(@RequestBody NoteModel model) {
        Integer userId = getCurrentUserId();
        if (userId != null) model.setUserId(userId);
        NoteModel result = noteService.createNote(model);
        return JsonResult.success(result);
    }

    @ApiOperation(value = "更新笔记")
    @PostMapping("/update")
    public JsonResult<Object> update(@RequestBody NoteModel model) {
        NoteModel result = noteService.updateNote(model);
        if (result == null) {
            return JsonResult.error("笔记不存在");
        }
        return JsonResult.success(result);
    }

    @ApiOperation(value = "删除笔记")
    @PostMapping("/delete")
    public JsonResult<Object> delete(@RequestParam Integer id) {
        noteService.deleteNote(id);
        return JsonResult.success();
    }

    @ApiOperation(value = "笔记转为文章草稿")
    @PostMapping("/{id}/convert-to-article")
    public JsonResult<Object> convertToArticle(@PathVariable Integer id) {
        NoteModel result = noteService.convertToArticle(id);
        if (result == null) {
            return JsonResult.error("笔记不存在");
        }
        return JsonResult.success(result);
    }

    @ApiOperation(value = "移动笔记到文件夹")
    @PostMapping("/move")
    public JsonResult<Object> moveNote(@RequestBody Map<String, Integer> params) {
        Integer noteId = params.get("noteId");
        Integer folderId = params.get("folderId");
        noteService.moveNote(noteId, folderId);
        return JsonResult.success();
    }

    @ApiOperation(value = "笔记排序")
    @PostMapping("/sort")
    public JsonResult<Object> sortNotes(@RequestBody List<Integer> noteIds) {
        noteService.sortNotes(noteIds);
        return JsonResult.success();
    }

    // ===== 文件夹管理接口 =====

    @ApiOperation(value = "获取笔记目录树")
    @GetMapping("/folder/tree")
    public JsonResult<Object> getFolderTree() {
        Integer userId = getCurrentUserId();
        if (userId == null) return JsonResult.error("未登录");
        List<NoteTreeDTO> tree = noteFolderService.getNoteTree(userId);
        return JsonResult.success(tree);
    }

    @ApiOperation(value = "新建文件夹")
    @PostMapping("/folder/create")
    public JsonResult<Object> createFolder(@RequestBody Map<String, Object> params) {
        Integer userId = getCurrentUserId();
        if (userId == null) return JsonResult.error("未登录");
        String folderName = (String) params.get("folderName");
        Integer parentId = params.get("parentId") != null ? (Integer) params.get("parentId") : 0;
        NoteTreeDTO result = noteFolderService.createFolder(userId, folderName, parentId);
        return JsonResult.success(result);
    }

    @ApiOperation(value = "重命名文件夹")
    @PostMapping("/folder/update")
    public JsonResult<Object> updateFolder(@RequestBody Map<String, Object> params) {
        Integer folderId = (Integer) params.get("folderId");
        String folderName = (String) params.get("folderName");
        NoteTreeDTO result = noteFolderService.updateFolder(folderId, folderName);
        if (result == null) return JsonResult.error("文件夹不存在");
        return JsonResult.success(result);
    }

    @ApiOperation(value = "删除文件夹")
    @PostMapping("/folder/delete")
    public JsonResult<Object> deleteFolder(@RequestParam Integer id) {
        noteFolderService.deleteFolder(id);
        return JsonResult.success();
    }
}

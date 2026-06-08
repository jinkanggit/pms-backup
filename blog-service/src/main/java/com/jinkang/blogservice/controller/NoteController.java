package com.jinkang.blogservice.controller;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.model.NoteModel;
import com.jinkang.blogservice.query.NoteQuery;
import com.jinkang.blogservice.query.PageRequestApi;
import com.jinkang.blogservice.entity.User;
import com.jinkang.blogservice.service.NoteService;
import com.jinkang.blogservice.service.UserService;
import com.jinkang.blogservice.util.JsonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@Api(tags = "笔记管理")
@Slf4j
@RestController
@RequestMapping("/note")
public class NoteController {

    @Resource
    private NoteService noteService;

    @Resource
    private UserService userService;

    @ApiOperation(value = "笔记列表")
    @PostMapping("/list")
    public JsonResult<Object> listPage(@RequestBody PageRequestApi<NoteQuery> request) {
        NoteQuery query = request.getBody();
        if (query == null) {
            query = new NoteQuery();
        }
        // 将PageRequestApi的分页参数传递给NoteQuery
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
        String userName = (String) SecurityUtils.getSubject().getPrincipal();
        if (userName != null) {
            User user = userService.getUserByUserName(userName);
            if (user != null) {
                model.setUserId(user.getId());
            }
        }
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

    @ApiOperation(value = "关联事务")
    @PostMapping("/{id}/link-event")
    public JsonResult<Object> linkEvent(@PathVariable Integer id, @RequestParam Integer eventId) {
        noteService.linkEvent(id, eventId);
        return JsonResult.success();
    }

    @ApiOperation(value = "取消关联事务")
    @PostMapping("/{id}/unlink-event/{eventId}")
    public JsonResult<Object> unlinkEvent(@PathVariable Integer id, @PathVariable Integer eventId) {
        noteService.unlinkEvent(id, eventId);
        return JsonResult.success();
    }
}

package com.jinkang.blogservice.controller;

import com.jinkang.blogservice.entity.RssFolder;
import com.jinkang.blogservice.model.RssFolderModel;
import com.jinkang.blogservice.service.RssFolderService;
import com.jinkang.blogservice.util.JsonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/rss/folder")
@Api(tags = "RSS文件夹管理")
public class RssFolderController {

    @Resource
    private RssFolderService rssFolderService;

    @PostMapping("/create")
    @ApiOperation(value = "创建文件夹")
    public JsonResult<RssFolder> createFolder(@RequestBody RssFolderModel model) {
        try {
            RssFolder folder = rssFolderService.createFolder(model);
            return JsonResult.success(folder);
        } catch (Exception e) {
            return JsonResult.error(e.getMessage());
        }
    }

    @PostMapping("/update")
    @ApiOperation(value = "更新文件夹")
    public JsonResult<RssFolder> updateFolder(@RequestBody RssFolderModel model) {
        try {
            RssFolder folder = rssFolderService.updateFolder(model);
            return JsonResult.success(folder);
        } catch (Exception e) {
            return JsonResult.error(e.getMessage());
        }
    }

    @PostMapping("/delete")
    @ApiOperation(value = "删除文件夹")
    public JsonResult<Void> deleteFolder(@RequestParam Integer id) {
        try {
            rssFolderService.deleteFolder(id);
            return JsonResult.success();
        } catch (Exception e) {
            return JsonResult.error(e.getMessage());
        }
    }

    @GetMapping("/list")
    @ApiOperation(value = "获取所有文件夹")
    public JsonResult<List<RssFolder>> listFolders() {
        return JsonResult.success(rssFolderService.findAllFolders());
    }

    @GetMapping("/tree")
    @ApiOperation(value = "获取文件夹树")
    public JsonResult<List<RssFolderModel>> getFolderTree() {
        return JsonResult.success(rssFolderService.getFolderTree());
    }
}

package com.jinkang.blogservice.controller;

import com.jinkang.blogservice.model.BookmarkSettingModel;
import com.jinkang.blogservice.service.AiAnalysisService;
import com.jinkang.blogservice.service.BookmarkSettingService;
import com.jinkang.blogservice.util.JsonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Api(tags = "书签设置")
@RestController
@RequestMapping("/bookmark/setting")
public class BookmarkSettingController {

    @Resource
    private BookmarkSettingService bookmarkSettingService;

    @Resource
    private AiAnalysisService aiAnalysisService;

    @ApiOperation(value = "获取所有书签设置")
    @GetMapping("/list")
    public JsonResult<Object> getAllSettings() {
        return JsonResult.success(bookmarkSettingService.getAllSettings());
    }

    @ApiOperation(value = "获取书签设置(统一接口)")
    @GetMapping("")
    public JsonResult<Object> getSettings() {
        List<BookmarkSettingModel> settings = bookmarkSettingService.getAllSettings();
        Map<String, Object> result = new HashMap<>();
        for (BookmarkSettingModel setting : settings) {
            result.put(setting.getConfigKey(), setting.getConfigValue());
        }
        return JsonResult.success(result);
    }

    @ApiOperation(value = "获取单个设置")
    @GetMapping("/get")
    public JsonResult<Object> getSetting(@RequestParam String key) {
        BookmarkSettingModel setting = bookmarkSettingService.getSettingByKey(key);
        if (setting == null) {
            return JsonResult.error("设置不存在");
        }
        return JsonResult.success(setting);
    }

    @ApiOperation(value = "保存单个设置")
    @PostMapping("/save")
    public JsonResult<Object> saveSetting(@RequestBody BookmarkSettingModel setting) {
        bookmarkSettingService.saveSetting(setting.getConfigKey(), setting.getConfigValue(), setting.getDescription());
        return JsonResult.success();
    }

    @ApiOperation(value = "保存书签设置(统一接口)")
    @PostMapping("")
    public JsonResult<Object> saveSettings(@RequestBody Map<String, Object> settings) {
        for (Map.Entry<String, Object> entry : settings.entrySet()) {
            bookmarkSettingService.saveSetting(entry.getKey(), entry.getValue().toString(), null);
        }
        return JsonResult.success();
    }

    @ApiOperation(value = "批量保存设置")
    @PostMapping("/saveBatch")
    public JsonResult<Object> saveSettingsBatch(@RequestBody List<BookmarkSettingModel> settings) {
        bookmarkSettingService.saveSettings(settings);
        return JsonResult.success();
    }

    @ApiOperation(value = "获取AI缓存信息")
    @GetMapping("/cache/info")
    public JsonResult<Object> getCacheInfo() {
        Map<String, Object> info = aiAnalysisService.getCacheInfo();
        return JsonResult.success(info);
    }

    @ApiOperation(value = "清空AI缓存")
    @PostMapping("/cache/clear")
    public JsonResult<Object> clearCache() {
        aiAnalysisService.clearCache();
        return JsonResult.success();
    }
}

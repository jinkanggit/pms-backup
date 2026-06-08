package com.jinkang.blogservice.controller;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.model.*;
import com.jinkang.blogservice.query.PageRequestApi;
import com.jinkang.blogservice.query.RssSourceQuery;
import com.jinkang.blogservice.service.RssFetchService;
import com.jinkang.blogservice.service.RssOpmlService;
import com.jinkang.blogservice.service.RssSourceService;
import com.jinkang.blogservice.util.JsonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/rss/source")
@Api(tags = "RSS订阅源管理")
public class RssSourceController {

    @Resource
    private RssSourceService rssSourceService;

    @Resource
    private RssFetchService rssFetchService;

    @Resource
    private RssOpmlService rssOpmlService;

    @PostMapping("/create")
    @ApiOperation(value = "添加订阅源")
    public JsonResult<RssSourceModel> createSource(@RequestBody RssSourceQuery query) {
        try {
            RssSourceModel model = rssSourceService.createSource(query);
            return JsonResult.success(model);
        } catch (Exception e) {
            return JsonResult.error(e.getMessage());
        }
    }

    @PostMapping("/update")
    @ApiOperation(value = "更新订阅源")
    public JsonResult<RssSourceModel> updateSource(@RequestBody RssSourceQuery query) {
        try {
            RssSourceModel model = rssSourceService.updateSource(query);
            return JsonResult.success(model);
        } catch (Exception e) {
            return JsonResult.error(e.getMessage());
        }
    }

    @PostMapping("/delete")
    @ApiOperation(value = "删除订阅源")
    public JsonResult<Void> deleteSource(@RequestParam Integer id) {
        try {
            rssSourceService.deleteSource(id);
            return JsonResult.success();
        } catch (Exception e) {
            return JsonResult.error(e.getMessage());
        }
    }

    @PostMapping("/get")
    @ApiOperation(value = "获取订阅源详情")
    public JsonResult<RssSourceModel> getSource(@RequestParam Integer id) {
        try {
            RssSourceModel model = rssSourceService.getSourceById(id);
            return JsonResult.success(model);
        } catch (Exception e) {
            return JsonResult.error(e.getMessage());
        }
    }

    @PostMapping("/list")
    @ApiOperation(value = "分页获取订阅源列表")
    public JsonResult<PageResult<RssSourceModel>> listSources(@RequestBody PageRequestApi<RssSourceQuery> pageRequest) {
        try {
            PageResult<RssSourceModel> result = rssSourceService.getSourcePage(
                    pageRequest.getBody(), pageRequest.getPage(), pageRequest.getSize());
            return JsonResult.success(result);
        } catch (Exception e) {
            return JsonResult.error(e.getMessage());
        }
    }

    @PostMapping("/rawXml")
    @ApiOperation(value = "获取原始XML内容")
    public JsonResult<String> getRawXml(@RequestParam Integer id) {
        try {
            RssSourceModel source = rssSourceService.getSourceById(id);
            String xml = rssFetchService.fetchRawXml(source.getFeedUrl());
            return JsonResult.success(xml);
        } catch (Exception e) {
            return JsonResult.error(e.getMessage());
        }
    }

    @PostMapping("/meta")
    @ApiOperation(value = "获取Feed元数据")
    public JsonResult<RssFeedMetaModel> getFeedMeta(@RequestParam Integer id) {
        try {
            RssSourceModel source = rssSourceService.getSourceById(id);
            RssFeedMetaModel meta = rssFetchService.fetchFeedMeta(source.getFeedUrl());
            return JsonResult.success(meta);
        } catch (Exception e) {
            return JsonResult.error(e.getMessage());
        }
    }

    @PostMapping("/fetch")
    @ApiOperation(value = "手动触发抓取")
    public JsonResult<RssFetchResultModel> manualFetch(@RequestParam Integer id) {
        try {
            RssFetchResultModel result = rssFetchService.fetchSource(id);
            return JsonResult.success(result);
        } catch (Exception e) {
            return JsonResult.error(e.getMessage());
        }
    }

    @PostMapping("/opml/import")
    @ApiOperation(value = "OPML导入")
    public JsonResult<RssOpmlImportModel> importOpml(@RequestParam("file") MultipartFile file) {
        try {
            RssOpmlImportModel result = rssOpmlService.importOpml(file);
            return JsonResult.success(result);
        } catch (Exception e) {
            return JsonResult.error(e.getMessage());
        }
    }

    @GetMapping("/opml/export")
    @ApiOperation(value = "OPML导出")
    public void exportOpml(HttpServletResponse response) {
        rssOpmlService.exportOpml(response);
    }
}

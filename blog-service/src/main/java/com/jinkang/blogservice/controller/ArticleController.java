package com.jinkang.blogservice.controller;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.model.ArticleModel;
import com.jinkang.blogservice.query.ArticleQuery;
import com.jinkang.blogservice.query.PageRequestApi;
import com.jinkang.blogservice.service.ArticleService;
import com.jinkang.blogservice.util.JsonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * @author: KingKang
 * @create: 2024-01-10
 */
@Api(tags = "文章管理")
@RestController
@RequestMapping("/article")
public class ArticleController {

    @Resource
    ArticleService articleService;

    /**
     * 文章列表
     *
     * @param articleBO
     * @return
     */
    @ApiOperation(value = "文章列表")
    @PostMapping("/list")
    public JsonResult<Object> listPage(@RequestBody @Valid PageRequestApi<ArticleQuery> articleBO) {
        PageResult<ArticleModel> articleList = articleService.getArticlePage(articleBO.getBody());
        return JsonResult.success(articleList);
    }

    /**
     * 添加文章
     *
     * @return
     */
    @ApiOperation(value = "添加文章")
    @PostMapping("/createOrUpdate")
    public JsonResult<Object> articleCreate(@RequestBody @Valid ArticleQuery article) {
        articleService.saveOrUpdateArticle(article);
        return JsonResult.success();
    }

    /**
     * 修改文章
     *
     * @return
     */
    @ApiOperation(value = "修改文章")
    @PostMapping("/update")
    public JsonResult<Object> articleUpdate(@RequestBody @Valid ArticleQuery article) {
        articleService.updateArticle(article);
        return JsonResult.success();
    }

    /**
     * 删除文章
     *
     * @return
     */
    @ApiOperation(value = "删除文章")
    @PostMapping("/delete")
    public JsonResult<Object> articleDelete(int id) {
        articleService.deleteArticle(id);
        return JsonResult.success();
    }

    /**
     * 根据文章id查找
     *
     * @param id
     * @return
     */
    @ApiOperation(value = "根据文章id查找")
    @PostMapping("/getArticle")
    public JsonResult<Object> getArticleById(int id) {
        ArticleModel article = articleService.findById(id);
        return JsonResult.success(article);
    }

    /**
     * 上传网站logo封面
     *
     * @param file
     * @return 返回logo地址
     */
    @ApiOperation(value = "上传网站logo封面")
    @PostMapping("upload")
    public JsonResult<String> uploadImg(@RequestParam(value = "file") MultipartFile file) {
        String s = articleService.uploadFile(file);
        return JsonResult.success(s);
    }

}


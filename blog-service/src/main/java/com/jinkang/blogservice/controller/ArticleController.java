package com.jinkang.blogservice.controller;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.model.ArticleModel;
import com.jinkang.blogservice.query.ArticleQuery;
import com.jinkang.blogservice.query.PageRequestApi;
import com.jinkang.blogservice.service.ArticleService;
import com.jinkang.blogservice.service.QiniuOssService;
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

    @Resource
    QiniuOssService qiniuOssService;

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
        // 给七牛云图片URL补签名
        if (articleList.getResult() != null) {
            articleList.getResult().forEach(a -> a.setImageUrl(qiniuOssService.signUrl(a.getImageUrl())));
        }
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
        if (article != null) {
            article.setImageUrl(qiniuOssService.signUrl(article.getImageUrl()));
        }
        return JsonResult.success(article);
    }

    /**
     * 上传网站logo封面
     *
     * @param file
     * @param articleId 文章ID，新建文章时可为空
     * @return 返回logo地址
     */
    @ApiOperation(value = "上传网站logo封面")
    @PostMapping("upload")
    public JsonResult<String> uploadImg(@RequestParam(value = "file") MultipartFile file,
                                        @RequestParam(value = "articleId", required = false) Integer articleId) {
        String s = articleService.uploadFileWithArticleId(file, articleId);
        return JsonResult.success(s);
    }

    /**
     * 上传封面图片
     *
     * @param file
     * @param articleId 文章ID，新建文章时可为空
     * @return 返回封面图片地址
     */
    @ApiOperation(value = "上传封面图片")
    @PostMapping("/upload/cover")
    public JsonResult<String> uploadCover(@RequestParam(value = "file") MultipartFile file,
                                          @RequestParam(value = "articleId", required = false) Integer articleId) {
        String s = articleService.uploadFileWithArticleId(file, articleId);
        return JsonResult.success(s);
    }

    /**
     * 上传背景音乐
     *
     * @param file
     * @return 返回背景音乐地址
     */
    @ApiOperation(value = "上传背景音乐")
    @PostMapping("/upload/audio")
    public JsonResult<String> uploadAudio(@RequestParam(value = "file") MultipartFile file) {
        String s = articleService.uploadAudioFile(file);
        return JsonResult.success(s);
    }

    /**
     * 删除封面图片
     *
     * @param filePath
     * @return 返回结果
     */
    @ApiOperation(value = "删除封面图片")
    @PostMapping("/delete/cover")
    public JsonResult<Object> deleteCover(@RequestParam(value = "filePath") String filePath) {
        articleService.deleteFile(filePath);
        return JsonResult.success();
    }

    /**
     * 删除背景音乐
     *
     * @param filePath
     * @return 返回结果
     */
    @ApiOperation(value = "删除背景音乐")
    @PostMapping("/delete/audio")
    public JsonResult<Object> deleteAudio(@RequestParam(value = "filePath") String filePath) {
        articleService.deleteFile(filePath);
        return JsonResult.success();
    }

    /**
     * AI生成文章内容
     *
     * @param request 包含标题和摘要的请求
     * @return 生成的HTML内容
     */
    @ApiOperation(value = "AI生成文章内容")
    @PostMapping("/generateByAi")
    public JsonResult<AiGenerateResult> generateByAi(@RequestBody GenerateByAiRequest request) {
        try {
            AiGenerateResult result = articleService.generateArticleByAi(request.getTitle());
            return JsonResult.success(result);
        } catch (Exception e) {
            return JsonResult.error(e.getMessage());
        }
    }

    public static class AiGenerateResult {
        private String content;
        private String description;
        private String categoryName;
        private java.util.List<String> tagList;

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public String getCategoryName() {
            return categoryName;
        }

        public void setCategoryName(String categoryName) {
            this.categoryName = categoryName;
        }

        public java.util.List<String> getTagList() {
            return tagList;
        }

        public void setTagList(java.util.List<String> tagList) {
            this.tagList = tagList;
        }
    }

    public static class GenerateByAiRequest {
        private String title;

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }
    }

}


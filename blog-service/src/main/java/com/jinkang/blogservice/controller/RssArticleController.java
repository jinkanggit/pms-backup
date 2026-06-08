package com.jinkang.blogservice.controller;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.model.RssArticleModel;
import com.jinkang.blogservice.query.PageRequestApi;
import com.jinkang.blogservice.query.RssArticleQuery;
import com.jinkang.blogservice.service.RssArticleService;
import com.jinkang.blogservice.util.JsonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/rss/article")
@Api(tags = "RSS文章阅读")
public class RssArticleController {

    @Resource
    private RssArticleService rssArticleService;

    @PostMapping("/list")
    @ApiOperation(value = "分页获取文章列表")
    public JsonResult<PageResult<RssArticleModel>> listArticles(@RequestBody PageRequestApi<RssArticleQuery> pageRequest) {
        try {
            PageResult<RssArticleModel> result = rssArticleService.getArticlePage(
                    pageRequest.getBody(), pageRequest.getPage(), pageRequest.getSize());
            return JsonResult.success(result);
        } catch (Exception e) {
            return JsonResult.error(e.getMessage());
        }
    }

    @PostMapping("/get")
    @ApiOperation(value = "获取文章详情（自动标记已读）")
    public JsonResult<RssArticleModel> getArticle(@RequestParam Integer id) {
        try {
            RssArticleModel model = rssArticleService.getArticleById(id);
            return JsonResult.success(model);
        } catch (Exception e) {
            return JsonResult.error(e.getMessage());
        }
    }

    @PostMapping("/markRead")
    @ApiOperation(value = "标记已读")
    public JsonResult<Void> markAsRead(@RequestParam Integer id) {
        try {
            rssArticleService.markAsRead(id);
            return JsonResult.success();
        } catch (Exception e) {
            return JsonResult.error(e.getMessage());
        }
    }

    @PostMapping("/markUnread")
    @ApiOperation(value = "标记未读")
    public JsonResult<Void> markAsUnread(@RequestParam Integer id) {
        try {
            rssArticleService.markAsUnread(id);
            return JsonResult.success();
        } catch (Exception e) {
            return JsonResult.error(e.getMessage());
        }
    }

    @PostMapping("/toggleStar")
    @ApiOperation(value = "切换收藏状态")
    public JsonResult<Void> toggleStar(@RequestParam Integer id) {
        try {
            rssArticleService.toggleStar(id);
            return JsonResult.success();
        } catch (Exception e) {
            return JsonResult.error(e.getMessage());
        }
    }

    @PostMapping("/batchRead")
    @ApiOperation(value = "批量标记已读")
    public JsonResult<Void> batchMarkAsRead(@RequestBody List<Integer> ids) {
        try {
            rssArticleService.batchMarkAsRead(ids);
            return JsonResult.success();
        } catch (Exception e) {
            return JsonResult.error(e.getMessage());
        }
    }

    @GetMapping("/unreadCount")
    @ApiOperation(value = "获取未读文章数")
    public JsonResult<Long> getUnreadCount() {
        return JsonResult.success(rssArticleService.getUnreadCount());
    }

    @GetMapping("/starredCount")
    @ApiOperation(value = "获取收藏文章数")
    public JsonResult<Long> getStarredCount() {
        return JsonResult.success(rssArticleService.getStarredCount());
    }

    @GetMapping("/export")
    @ApiOperation(value = "导出文章")
    public ResponseEntity<byte[]> exportArticle(@RequestParam Integer id, @RequestParam(defaultValue = "markdown") String format) {
        try {
            RssArticleModel article = rssArticleService.getArticleById(id);
            String content;
            String fileName;
            String contentType;

            if ("markdown".equalsIgnoreCase(format)) {
                content = convertToMarkdown(article);
                fileName = sanitizeFileName(article.getTitle()) + ".md";
                contentType = "text/markdown; charset=UTF-8";
            } else {
                // 默认 markdown
                content = convertToMarkdown(article);
                fileName = sanitizeFileName(article.getTitle()) + ".md";
                contentType = "text/markdown; charset=UTF-8";
            }

            byte[] bytes = content.getBytes(StandardCharsets.UTF_8);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType(contentType));
            headers.setContentDispositionFormData("attachment", fileName);
            headers.setContentLength(bytes.length);

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(bytes);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    private String sanitizeFileName(String title) {
        if (title == null) return "article";
        return title.replaceAll("[^a-zA-Z0-9\u4e00-\u9fa5_-]", "_").substring(0, Math.min(title.length(), 100));
    }

    private String convertToMarkdown(RssArticleModel article) {
        StringBuilder sb = new StringBuilder();
        
        // 标题
        sb.append("# ").append(article.getTitle() != null ? article.getTitle() : "无标题").append("\n\n");
        
        // 元数据
        sb.append("- **来源**: ").append(article.getSourceName() != null ? article.getSourceName() : "未知来源").append("\n");
        if (article.getAuthor() != null) {
            sb.append("- **作者**: ").append(article.getAuthor()).append("\n");
        }
        if (article.getPublishedAt() != null) {
            sb.append("- **发布时间**: ").append(article.getPublishedAt()).append("\n");
        }
        if (article.getLink() != null) {
            sb.append("- **原文链接**: [").append(article.getLink()).append("](").append(article.getLink()).append(")\n");
        }
        sb.append("\n---\n\n");
        
        // 内容
        if (article.getContent() != null && !article.getContent().isEmpty()) {
            // 简单的 HTML 转 Markdown
            String htmlContent = article.getContent();
            try {
                Document doc = Jsoup.parse(htmlContent);
                // 获取纯文本，但保留一些格式
                String plainText = doc.text();
                sb.append(plainText);
            } catch (Exception e) {
                sb.append(htmlContent);
            }
        } else if (article.getSummary() != null) {
            sb.append(article.getSummary());
        }
        
        // 导出时间
        sb.append("\n\n---\n\n");
        sb.append("*导出时间: ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("*");
        
        return sb.toString();
    }
}

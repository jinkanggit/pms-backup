package com.jinkang.blogservice.service.Impl;

import cn.hutool.core.util.StrUtil;
import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.entity.Article;
import com.jinkang.blogservice.entity.ArticleTagEntity;
import com.jinkang.blogservice.entity.Category;
import com.jinkang.blogservice.entity.Tag;
import com.jinkang.blogservice.entity.User;
import com.jinkang.blogservice.enumerate.ArticleArtStatusEnum;
import com.jinkang.blogservice.model.ArticleModel;
import com.jinkang.blogservice.model.ArticleTagModel;
import com.jinkang.blogservice.model.CategoryModel;
import com.jinkang.blogservice.model.TagModel;
import com.jinkang.blogservice.query.ArticleQuery;
import com.jinkang.blogservice.query.CategoryQuery;
import com.jinkang.blogservice.repository.ArticleRepository;
import com.jinkang.blogservice.repository.ArticleTagRepository;
import com.jinkang.blogservice.repository.CategroyRepository;
import com.jinkang.blogservice.repository.TagRepository;
import com.jinkang.blogservice.service.ArticleService;
import com.jinkang.blogservice.service.DeepSeekService;
import com.jinkang.blogservice.service.EmailService;
import com.jinkang.blogservice.service.QiniuOssService;
import com.jinkang.blogservice.util.FileUtils;
import com.jinkang.blogservice.util.FileValidator;
import com.jinkang.blogservice.util.PageUtil;
import com.jinkang.blogservice.util.WordCountUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.persistence.criteria.Predicate;
import javax.annotation.Resource;
import java.io.*;
import java.util.*;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ArticleServiceImpl implements ArticleService {

    @Value("${upload.local.path}")
    private String localPath;

    @Value("${upload.local.url}")
    private String localUrl;

    public static final String ARTICLE = "articles/";

    @Resource
    private ArticleRepository articleRepository;

    @Resource
    private ArticleTagRepository articleTagRepository;

    @Resource
    private TagRepository tagRepository;

    @Resource
    private CategroyRepository categroyRepository;

    @Resource
    private UserServiceImp userService;

    @Resource
    private EmailService emailService;

    @Resource
    private DeepSeekService deepSeekService;

    @Resource
    private QiniuOssService qiniuOssService;

    @Resource
    private Executor asyncExecutor;

    @Override
    public PageResult<ArticleModel> getArticlePage(ArticleQuery articleQuery) {
        final ArticleQuery query = articleQuery != null ? articleQuery : new ArticleQuery();

        // 使用Specification动态构建查询条件，由数据库完成过滤+排序+分页
        Specification<Article> spec = (root, criteriaQuery, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (!StrUtil.isBlank(query.getTitle())) {
                predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("title")),
                        "%" + query.getTitle().toLowerCase() + "%"));
            }
            if (query.getCategoryId() != null) {
                predicates.add(criteriaBuilder.equal(root.get("categoryId"), query.getCategoryId()));
            }
            if (query.getArtStatus() != null) {
                predicates.add(criteriaBuilder.equal(root.get("artStatus"), query.getArtStatus()));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };

        int page = query.getPage() <= 0 ? 0 : query.getPage() - 1;
        int size = query.getSize() <= 0 ? 10 : query.getSize();
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "updateTime"));

        Page<Article> articlePage = articleRepository.findAll(spec, pageable);

        List<ArticleModel> articleModels = articlePage.getContent().stream()
                .map(article -> transformArticle(article.getId(), article))
                .collect(Collectors.toList());

        return new PageResult<>(articleModels, pageable, articlePage.getTotalElements());
    }

    @Override
    @Transactional
    public void saveOrUpdateArticle(ArticleQuery articleQuery) {
        // 获取旧文章信息（更新时用于对比图片变化）
        Article oldArticle = null;
        if (articleQuery.getArticleId() != null) {
            oldArticle = articleRepository.findById(articleQuery.getArticleId()).orElse(null);
        }

        Article article = new Article();
        if (articleQuery.getArticleId() != null) {
            article.setId(articleQuery.getArticleId());
        }
        article.setArtStatus(articleQuery.getArtStatus());
        article.setContent(articleQuery.getContent());

        String userName = (String) SecurityUtils.getSubject().getPrincipal();
        User user = userService.getUserByUserName(userName);
        article.setAuthor(user.getUserName());
        article.setUserId(user.getId());
        article.setDescription(articleQuery.getDescription());
        article.setTitle(articleQuery.getTitle());
        // 更新时保留原浏览量，新建时设为0
        if (articleQuery.getArticleId() != null && oldArticle != null) {
            article.setViews(oldArticle.getViews());
        } else {
            article.setViews(0L);
        }

        String categoryName = articleQuery.getCategoryName();
        if (StrUtil.isBlank(categoryName) || "未分类".equals(categoryName)) {
            categoryName = "未分类";
        }

        Category newCategory = null;
        List<Category> allCategories = categroyRepository.findAll();
        for (Category category : allCategories) {
            if (categoryName.equals(category.getCategoryName())) {
                newCategory = category;
                break;
            }
        }

        if (newCategory == null && !(ArticleArtStatusEnum.DRAFT == articleQuery.getArtStatus())) {
            CategoryModel categoryModel = new CategoryModel();
            categoryModel.setCategoryName(categoryName);
            Category category = new Category();
            category.setCategoryName(categoryName);
            newCategory = categroyRepository.save(category);
        }

        if (newCategory != null) {
            article.setCategoryId(newCategory.getCategoryId());
        } else {
            article.setCategoryId(0);
        }
        article.setImageUrl(articleQuery.getImageUrl());
        article.setTotalWords(WordCountUtil.wordCount(articleQuery.getContent()));
        article.setCommentableId(0);
        article.setArtStatus(articleQuery.getArtStatus());

        List<String> tagNames = articleQuery.getTagNameList();
        List<Integer> tagIds = new ArrayList<>();
        if (tagNames != null && tagNames.size() > 0) {
            for (String tagName : tagNames) {
                if (tagName != null && !tagName.trim().isEmpty()) {
                    Tag tag = null;
                    List<Tag> allTags = tagRepository.findAll();
                    for (Tag t : allTags) {
                        if (tagName.equals(t.getTagName())) {
                            tag = t;
                            break;
                        }
                    }
                    if (tag == null) {
                        TagModel tagModel = new TagModel();
                        tagModel.setTagName(tagName);
                        Tag newTag = new Tag();
                        newTag.setTagName(tagName);
                        tag = tagRepository.save(newTag);
                    }
                    tagIds.add(tag.getId());
                }
            }
        }

        if (articleQuery.getArticleId() != null) {
            List<ArticleTagEntity> existingTags = articleTagRepository.findByArticleId(articleQuery.getArticleId());
            articleTagRepository.deleteAll(existingTags);
        }

        Article saveArticle = articleRepository.saveAndFlush(article);

        // 将draft目录中的图片迁移到文章目录
        migrateDraftImages(saveArticle);

        if (tagIds.size() > 0) {
            List<ArticleTagEntity> articleTagEntities = new ArrayList<>();
            for (Integer tagId : tagIds) {
                ArticleTagEntity entity = new ArticleTagEntity();
                entity.setArticleId(saveArticle.getId());
                entity.setTagId(tagId);
                articleTagEntities.add(entity);
            }
            articleTagRepository.saveAll(articleTagEntities);
        }

        // 清理旧图片：对比新旧封面图和内容中的图片
        if (oldArticle != null) {
            cleanupOldImages(oldArticle, articleQuery);
        }

        if (Boolean.TRUE.equals(articleQuery.getSendToYoudao()) && 
            articleQuery.getYoudaoEmail() != null && 
            !articleQuery.getYoudaoEmail().trim().isEmpty()) {
            
            final Integer articleId = saveArticle.getId();
            final String email = articleQuery.getYoudaoEmail();
            final String finalCategoryName = categoryName;
            
            saveArticle.setSendToYoudao(true);
            saveArticle.setYoudaoEmail(email);
            saveArticle.setEmailSendStatus(1);
            articleRepository.saveAndFlush(saveArticle);
            
            asyncExecutor.execute(() -> {
                try {
                    Thread.sleep(1000);
                    Article savedArticle = articleRepository.findById(articleId).orElse(null);
                    if (savedArticle != null) {
                        boolean success = sendArticleToYoudaoNote(savedArticle, email, finalCategoryName);
                        if (success) {
                            savedArticle.setEmailSendStatus(2);
                            articleRepository.saveAndFlush(savedArticle);
                        }
                    }
                } catch (Exception e) {
                    log.error("异步发送至有道云笔记失败: {}", e.getMessage());
                }
            });
        }
    }

    private boolean sendArticleToYoudaoNote(Article article, String email, String categoryName) {
        try {
            String subject = "有道云笔记 - " + article.getTitle();
            
            StringBuilder markdownContent = new StringBuilder();
            markdownContent.append("# ").append(article.getTitle()).append("\n\n");
            
            if (article.getDescription() != null && !article.getDescription().isEmpty()) {
                markdownContent.append("**摘要：**").append(article.getDescription()).append("\n\n");
            }
            
            if (categoryName != null && !categoryName.isEmpty()) {
                markdownContent.append("**分类：**").append(categoryName).append("\n\n");
            }
            
            markdownContent.append("---\n\n");
            
            String content = article.getContent();
            String plainText = convertContentToPlainText(content);
            markdownContent.append(plainText);
            
            emailService.sendSimpleEmail(email, subject, markdownContent.toString());
            log.info("文章已发送至有道云笔记: {}", email);
            return true;
        } catch (Exception e) {
            log.error("发送至有道云笔记失败: {}", e.getMessage());
            return false;
        }
    }

    private String convertContentToPlainText(String content) {
        if (content == null || content.isEmpty()) {
            return "";
        }
        
        if (content.trim().startsWith("[")) {
            try {
                return convertJsonToPlainText(content);
            } catch (Exception e) {
                log.warn("JSON格式解析失败，尝试作为HTML处理: {}", e.getMessage());
                return convertHtmlToMarkdown(content);
            }
        }
        
        return convertHtmlToMarkdown(content);
    }

    private String convertJsonToPlainText(String jsonContent) {
        StringBuilder plainText = new StringBuilder();
        
        String normalized = jsonContent.trim();
        if (normalized.startsWith("[")) {
            try {
                com.alibaba.fastjson.JSONArray nodes = com.alibaba.fastjson.JSONArray.parseArray(normalized);
                
                for (int i = 0; i < nodes.size(); i++) {
                    com.alibaba.fastjson.JSONObject node = nodes.getJSONObject(i);
                    String type = node.getString("type");
                    if (type == null) {
                        type = "paragraph";
                    }
                    com.alibaba.fastjson.JSONArray children = node.getJSONArray("children");
                    
                    if (children != null) {
                        String lineText = extractTextFromChildren(children);
                        
                        if (lineText.trim().isEmpty()) {
                            continue;
                        }
                        
                        switch (type) {
                            case "header1":
                                plainText.append("# ").append(lineText).append("\n\n");
                                break;
                            case "header2":
                                plainText.append("## ").append(lineText).append("\n\n");
                                break;
                            case "header3":
                                plainText.append("### ").append(lineText).append("\n\n");
                                break;
                            case "header4":
                                plainText.append("#### ").append(lineText).append("\n\n");
                                break;
                            case "header5":
                                plainText.append("##### ").append(lineText).append("\n\n");
                                break;
                            case "header6":
                                plainText.append("###### ").append(lineText).append("\n\n");
                                break;
                            case "paragraph":
                                plainText.append(lineText).append("\n\n");
                                break;
                            case "quote":
                                plainText.append("> ").append(lineText).append("\n\n");
                                break;
                            case "bulleted-list":
                                plainText.append(lineText).append("\n");
                                break;
                            case "numbered-list":
                                plainText.append(lineText).append("\n");
                                break;
                            case "code":
                                plainText.append("```\n").append(lineText).append("\n```\n\n");
                                break;
                            default:
                                plainText.append(lineText).append("\n\n");
                                break;
                        }
                    }
                }
            } catch (Exception e) {
                log.error("解析JSON内容失败: {}", e.getMessage());
                return jsonContent;
            }
        }
        
        return plainText.toString().trim();
    }

    private String extractTextFromChildren(com.alibaba.fastjson.JSONArray children) {
        StringBuilder text = new StringBuilder();
        
        for (int j = 0; j < children.size(); j++) {
            com.alibaba.fastjson.JSONObject child = children.getJSONObject(j);
            String childText = child.getString("text");
            if (childText == null) {
                childText = "";
            }
            
            boolean bold = child.getBooleanValue("bold");
            boolean italic = child.getBooleanValue("italic");
            boolean code = child.getBooleanValue("code");
            
            if (code && !childText.isEmpty()) {
                text.append("`").append(childText).append("`");
            } else if (bold && italic && !childText.isEmpty()) {
                text.append("***").append(childText).append("***");
            } else if (bold && !childText.isEmpty()) {
                text.append("**").append(childText).append("**");
            } else if (italic && !childText.isEmpty()) {
                text.append("*").append(childText).append("*");
            } else {
                text.append(childText);
            }
        }
        
        return text.toString();
    }

    private String convertHtmlToMarkdown(String html) {
        if (html == null || html.isEmpty()) {
            return "";
        }
        
        String markdown = html;
        
        markdown = markdown.replaceAll("<h1[^>]*>(.*?)</h1>", "# $1\n\n");
        markdown = markdown.replaceAll("<h2[^>]*>(.*?)</h2>", "## $1\n\n");
        markdown = markdown.replaceAll("<h3[^>]*>(.*?)</h3>", "### $1\n\n");
        markdown = markdown.replaceAll("<h4[^>]*>(.*?)</h4>", "#### $1\n\n");
        markdown = markdown.replaceAll("<h5[^>]*>(.*?)</h5>", "##### $1\n\n");
        markdown = markdown.replaceAll("<h6[^>]*>(.*?)</h6>", "###### $1\n\n");
        
        markdown = markdown.replaceAll("<strong[^>]*>(.*?)</strong>", "**$1**");
        markdown = markdown.replaceAll("<b[^>]*>(.*?)</b>", "**$1**");
        markdown = markdown.replaceAll("<em[^>]*>(.*?)</em>", "*$1*");
        markdown = markdown.replaceAll("<i[^>]*>(.*?)</i>", "*$1*");
        
        markdown = markdown.replaceAll("<p[^>]*>(.*?)</p>", "$1\n\n");
        
        markdown = markdown.replaceAll("<br\\s*/?>", "\n");
        markdown = markdown.replaceAll("<hr\\s*/?>", "\n---\n\n");
        
        markdown = markdown.replaceAll("<li[^>]*>(.*?)</li>", "- $1\n");
        markdown = markdown.replaceAll("<ul[^>]*>(.*?)</ul>", "$1\n");
        markdown = markdown.replaceAll("<ol[^>]*>(.*?)</ol>", "$1\n");
        
        markdown = markdown.replaceAll("<a[^>]*href=\"([^\"]*)\"[^>]*>(.*?)</a>", "[$2]($1)");
        
        markdown = markdown.replaceAll("<img[^>]*src=\"([^\"]*)\"[^>]*alt=\"([^\"]*)\"[^>]*/?>", "![$2]($1)");
        markdown = markdown.replaceAll("<img[^>]*src=\"([^\"]*)\"[^>]*/?>", "![]($1)");
        
        markdown = markdown.replaceAll("<blockquote[^>]*>(.*?)</blockquote>", "> $1\n\n");
        
        markdown = markdown.replaceAll("<code[^>]*>(.*?)</code>", "`$1`");
        markdown = markdown.replaceAll("<pre[^>]*><code[^>]*>(.*?)</code></pre>", "```\n$1\n```\n\n");
        
        markdown = markdown.replaceAll("<[^>]+>", "");
        
        markdown = markdown.replaceAll("&nbsp;", " ");
        markdown = markdown.replaceAll("&amp;", "&");
        markdown = markdown.replaceAll("&lt;", "<");
        markdown = markdown.replaceAll("&gt;", ">");
        markdown = markdown.replaceAll("&quot;", "\"");
        markdown = markdown.replaceAll("&#39;", "'");
        
        markdown = markdown.replaceAll("\n{3,}", "\n\n");
        
        return markdown.trim();
    }

    @Override
    public void updateArticle(ArticleQuery articleQuery) {
        Article article = new ObjectMapper().convertValue(articleQuery, Article.class);
        articleRepository.saveAndFlush(article);
    }

    @Override
    public void deleteArticle(Integer articleId) {
        Optional<Article> articleOpt = articleRepository.findById(articleId);
        if (articleOpt.isPresent()) {
            Article article = articleOpt.get();
            // 删除封面图
            String imageUrl = article.getImageUrl();
            if (imageUrl != null && !imageUrl.isEmpty()) {
                deleteFile(imageUrl);
            }
            // 删除文章内容中的图片
            deleteContentImages(article.getContent());
            // 删除OSS中该文章的整个目录
            if (qiniuOssService.isEnabled()) {
                qiniuOssService.deleteByPrefix("articles/" + articleId + "/");
            }
        }
        articleRepository.deleteById(articleId);
    }

    @Override
    public ArticleModel findById(Integer articleId) {
        Article art = articleRepository.findById(articleId).orElse(null);
        if (art == null) {
            return null;
        }
        return transformArticle(articleId, art);
    }

    private ArticleModel transformArticle(Integer articleId, Article art) {
        ArticleModel articleModel = new ArticleModel();

        articleModel.setAuthor(art.getAuthor());
        articleModel.setArticleId(art.getId());
        articleModel.setContent(art.getContent());
        articleModel.setDescription(art.getDescription());
        articleModel.setTitle(art.getTitle());
        articleModel.setArtStatus(art.getArtStatus());
        articleModel.setViews(art.getViews());
        articleModel.setImageUrl(art.getImageUrl());
        articleModel.setEmailSendStatus(art.getEmailSendStatus());

        Optional<Category> category = categroyRepository.findById(art.getCategoryId());
        articleModel.setCategoryName(category.isPresent() ? category.get().getCategoryName() : "");
        articleModel.setCommentableId(art.getCommentableId());
        articleModel.setTotalWords(art.getTotalWords());

        // 按articleId查询标签关联，避免全表加载
        List<ArticleTagEntity> articleTags = articleTagRepository.findByArticleId(articleId);
        List<Integer> tagIds = articleTags.stream()
                .map(ArticleTagEntity::getTagId)
                .collect(Collectors.toList());

        List<Tag> tagList = tagIds.isEmpty() ? Collections.emptyList() : tagRepository.findByIdIn(tagIds);

        articleModel.setTagList(tagList);
        articleModel.setTagNameList(tagList.stream().map(Tag::getTagName).collect(Collectors.toList()));
        return articleModel;
    }

    @Override
    public String uploadFile(MultipartFile file) {
        FileValidator.validateImageFile(file);
        return doUploadFile(file, ARTICLE);
    }

    @Override
    public String uploadFileWithArticleId(MultipartFile file, Integer articleId) {
        FileValidator.validateImageFile(file);
        // 按文章ID存储，格式: articles/{articleId}/ 或 articles/draft/
        String category = (articleId != null) ? "articles/" + articleId + "/" : "articles/draft/";
        return doUploadFile(file, category);
    }

    @Override
    public String uploadFileToCategory(MultipartFile file, String category) {
        FileValidator.validateImageFile(file);
        return doUploadFile(file, category);
    }

    public String uploadAudioFile(MultipartFile file) {
        FileValidator.validateAudioFile(file);
        return doUploadFile(file, "audio/");
    }

    private String doUploadFile(MultipartFile file, String category) {
        if (qiniuOssService.isEnabled()) {
            return qiniuOssService.upload(file, category);
        }
        try {
            String md5 = FileUtils.getMd5(file.getInputStream());
            String extName = FileUtils.getExtName(file.getOriginalFilename());
            String fileName = md5 + extName;
            if (!exists(category + fileName)) {
                upload(category, fileName, file.getInputStream());
            }
            return getFileAccessUrl(category + fileName);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("文件上传失败");
        }
        return null;
    }

    @Override
    public void deleteFile(String filePath) {
        try {
            if (filePath != null && !filePath.isEmpty()) {
                if (qiniuOssService.isEnabled() && filePath.startsWith("http")) {
                    qiniuOssService.delete(filePath);
                    return;
                }
                String relativePath = filePath;
                if (filePath.contains(localUrl)) {
                    relativePath = filePath.substring(filePath.indexOf(localUrl) + localUrl.length());
                }
                File file = new File(localPath + relativePath);
                if (file.exists()) {
                    boolean deleted = file.delete();
                    if (deleted) {
                        log.info("文件删除成功: {}", filePath);
                    } else {
                        log.warn("文件删除失败: {}", filePath);
                    }
                } else {
                    log.warn("文件不存在: {}", filePath);
                }
            }
        } catch (Exception e) {
            log.error("删除文件异常: {}", e.getMessage());
        }
    }

    @Override
    public List<Map<String, Integer>> getArticleInLastWeek() {
        return articleRepository.getArticleInLastWeek();
    }

    public Boolean exists(String filePath) {
        return new File(localPath + localUrl).exists();
    }

    public String getFileAccessUrl(String filePath) {
        return localUrl + filePath;
    }

    public void upload(String path, String fileName, InputStream inputStream) throws IOException {
        File directory = new File(localPath + path);
        if (!directory.exists()) {
            if (!directory.mkdirs()) {
                log.error("创建目录失败");
            }
        }
        File file = new File(localPath + path + fileName);
        if (file.createNewFile()) {
            BufferedInputStream bis = new BufferedInputStream(inputStream);
            BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(file));
            byte[] bytes = new byte[1024];
            int length;
            while ((length = bis.read(bytes)) != -1) {
                bos.write(bytes, 0, length);
            }
            bos.flush();
            inputStream.close();
            bis.close();
            bos.close();
        }
    }

    @Override
    public com.jinkang.blogservice.controller.ArticleController.AiGenerateResult generateArticleByAi(String title) {
        com.jinkang.blogservice.controller.ArticleController.AiGenerateResult result = new com.jinkang.blogservice.controller.ArticleController.AiGenerateResult();
        
        try {
            if (!deepSeekService.isEnabled() || deepSeekService.getApiKey() == null || deepSeekService.getApiKey().isEmpty()) {
                log.warn("AI服务未启用或API Key未配置，使用模拟数据返回");
                result.setContent(generateMockContent(title, null));
                result.setDescription("这是AI生成的摘要：" + title);
                result.setCategoryName("AI生成");
                result.setTagList(java.util.Arrays.asList("AI", "技术"));
                return result;
            }

            StringBuilder prompt = new StringBuilder();
            prompt.append("请根据以下标题生成文章的摘要、类别、标签和完整内容。\n\n");
            prompt.append("标题：").append(title).append("\n\n");
            prompt.append("要求：\n");
            prompt.append("1. 生成一个简洁的摘要（50字以内）\n");
            prompt.append("2. 推荐一个合适的类别（如：技术、生活、学习、工作等）\n");
            prompt.append("3. 推荐3-5个相关标签\n");
            prompt.append("4. 生成一篇完整的文章内容，内容丰富、结构清晰、有深度\n");
            prompt.append("5. 使用HTML格式输出文章内容，包含<p>、<h2>、<h3>等标签\n");
            prompt.append("\n请严格按照以下JSON格式返回，不要包含其他内容：\n");
            prompt.append("{\n");
            prompt.append("  \"description\": \"摘要内容\",\n");
            prompt.append("  \"category\": \"类别名称\",\n");
            prompt.append("  \"tags\": [\"标签1\", \"标签2\", \"标签3\"],\n");
            prompt.append("  \"content\": \"HTML格式的文章内容\"\n");
            prompt.append("}\n");

            String aiResponse = deepSeekService.chat(java.util.Arrays.asList(
                new com.jinkang.blogservice.model.ChatMessage("user", prompt.toString())
            ));

            log.info("AI生成响应长度: {}", aiResponse != null ? aiResponse.length() : 0);

            if (aiResponse != null && !aiResponse.trim().isEmpty()) {
                String cleanedResponse = aiResponse.trim();
                if (cleanedResponse.startsWith("```json")) {
                    cleanedResponse = cleanedResponse.substring(7);
                }
                if (cleanedResponse.startsWith("```")) {
                    cleanedResponse = cleanedResponse.substring(3);
                }
                if (cleanedResponse.endsWith("```")) {
                    cleanedResponse = cleanedResponse.substring(0, cleanedResponse.length() - 3);
                }
                cleanedResponse = cleanedResponse.trim();

                com.alibaba.fastjson.JSONObject jsonObject = com.alibaba.fastjson.JSONObject.parseObject(cleanedResponse);
                
                result.setDescription(jsonObject.getString("description"));
                result.setCategoryName(jsonObject.getString("category"));
                result.setContent(jsonObject.getString("content"));
                
                com.alibaba.fastjson.JSONArray tagsArray = jsonObject.getJSONArray("tags");
                if (tagsArray != null) {
                    java.util.List<String> tags = new java.util.ArrayList<>();
                    for (int i = 0; i < tagsArray.size(); i++) {
                        tags.add(tagsArray.getString(i));
                    }
                    result.setTagList(tags);
                } else {
                    result.setTagList(new java.util.ArrayList<>());
                }

                if (result.getContent() == null || result.getContent().trim().isEmpty()) {
                    result.setContent(generateMockContent(title, result.getDescription()));
                }
                
                return result;
            }
            throw new RuntimeException("AI生成内容为空");
        } catch (Exception e) {
            log.error("AI生成文章内容失败: {}，使用模拟数据返回", e.getMessage());
            result.setContent(generateMockContent(title, null));
            result.setDescription("这是AI生成的摘要：" + title);
            result.setCategoryName("AI生成");
            result.setTagList(java.util.Arrays.asList("AI", "技术"));
            return result;
        }
    }

    @Override
    public String generateArticleContentByAi(String title, String description) {
        try {
            if (!deepSeekService.isEnabled() || deepSeekService.getApiKey() == null || deepSeekService.getApiKey().isEmpty()) {
                log.warn("AI服务未启用或API Key未配置，使用模拟数据返回");
                return generateMockContent(title, description);
            }

            StringBuilder prompt = new StringBuilder();
            prompt.append("请根据以下标题和摘要生成一篇完整的文章内容。\n\n");
            prompt.append("标题：").append(title).append("\n");
            if (description != null && !description.trim().isEmpty()) {
                prompt.append("摘要：").append(description).append("\n");
            }
            prompt.append("\n要求：\n");
            prompt.append("1. 生成内容丰富、结构清晰、有深度的文章\n");
            prompt.append("2. 使用HTML格式输出，包含<p>、<h2>、<h3>等标签\n");
            prompt.append("3. 直接输出HTML内容，不要包含```html等标记\n");
            prompt.append("4. 文章长度适中，至少包含5-8个段落\n");

            String aiContent = deepSeekService.chat(java.util.Arrays.asList(
                new com.jinkang.blogservice.model.ChatMessage("user", prompt.toString())
            ));

            log.info("AI生成内容长度: {}", aiContent != null ? aiContent.length() : 0);

            if (aiContent != null && !aiContent.trim().isEmpty()) {
                String cleanedContent = aiContent.trim();
                if (cleanedContent.startsWith("```html")) {
                    cleanedContent = cleanedContent.substring(7);
                }
                if (cleanedContent.startsWith("```")) {
                    cleanedContent = cleanedContent.substring(3);
                }
                if (cleanedContent.endsWith("```")) {
                    cleanedContent = cleanedContent.substring(0, cleanedContent.length() - 3);
                }
                return cleanedContent.trim();
            }
            throw new RuntimeException("AI生成内容为空");
        } catch (Exception e) {
            log.error("AI生成文章内容失败: {}，使用模拟数据返回", e.getMessage());
            return generateMockContent(title, description);
        }
    }

    private String generateMockContent(String title, String description) {
        StringBuilder content = new StringBuilder();
        content.append("<h2>").append(title).append("</h2>\n\n");
        
        if (description != null && !description.trim().isEmpty()) {
            content.append("<p><strong>摘要：</strong>").append(description).append("</p>\n\n");
        }
        
        content.append("<p>这是一篇由AI模拟生成的测试文章。在实际环境中，这里会显示由DeepSeek AI生成的完整文章内容。</p>\n\n");
        content.append("<h3>第一部分：引言</h3>\n\n");
        content.append("<p>").append(title).append("是一个非常有意义的话题。本文将从多个角度进行探讨，帮助读者更好地理解和掌握相关知识。</p>\n\n");
        content.append("<h3>第二部分：核心内容</h3>\n\n");
        content.append("<p>在这一部分，我们将深入分析主题的关键要素。首先，我们需要了解基本概念和背景信息。其次，我们将探讨实践中的应用场景和案例。</p>\n\n");
        content.append("<h3>第三部分：实践建议</h3>\n\n");
        content.append("<p>基于以上分析，我们提出以下几点建议：第一，建立系统化的学习框架；第二，注重实践与理论相结合；第三，持续跟进最新发展动态。</p>\n\n");
        content.append("<h3>结语</h3>\n\n");
        content.append("<p>希望本文能够为您提供有价值的参考信息。如果您有任何疑问或建议，欢迎在评论区交流讨论。</p>");
        
        return content.toString();
    }

    /**
     * 清理旧图片：对比新旧封面图和内容中的图片，删除不再使用的
     */
    private void cleanupOldImages(Article oldArticle, ArticleQuery newArticleQuery) {
        // 1. 封面图变化时删除旧封面
        String oldCover = oldArticle.getImageUrl();
        String newCover = newArticleQuery.getImageUrl();
        if (oldCover != null && !oldCover.isEmpty() && !oldCover.equals(newCover)) {
            deleteFile(oldCover);
        }

        // 2. 内容中图片变化时删除旧图片
        Set<String> oldImages = extractImageUrls(oldArticle.getContent());
        Set<String> newImages = extractImageUrls(newArticleQuery.getContent());
        // 找出旧内容中有但新内容中没有的图片
        for (String oldImg : oldImages) {
            if (!newImages.contains(oldImg)) {
                deleteFile(oldImg);
            }
        }
    }

    /**
     * 从文章内容中提取所有图片URL
     */
    private Set<String> extractImageUrls(String content) {
        Set<String> urls = new HashSet<>();
        if (content == null || content.isEmpty()) {
            return urls;
        }
        // 匹配HTML img标签中的src
        java.util.regex.Matcher htmlMatcher = java.util.regex.Pattern.compile("<img[^>]+src=\"([^\"]+)\"").matcher(content);
        while (htmlMatcher.find()) {
            urls.add(htmlMatcher.group(1));
        }
        // 匹配Slate JSON中的url字段
        java.util.regex.Matcher jsonMatcher = java.util.regex.Pattern.compile("\"url\"\\s*:\\s*\"(http[^\"]+)\"").matcher(content);
        while (jsonMatcher.find()) {
            urls.add(jsonMatcher.group(1));
        }
        return urls;
    }

    /**
     * 删除文章内容中的所有图片
     */
    private void deleteContentImages(String content) {
        Set<String> urls = extractImageUrls(content);
        for (String url : urls) {
            deleteFile(url);
        }
    }

    /**
     * 将draft目录中的图片迁移到文章目录，并更新文章中的URL
     */
    private void migrateDraftImages(Article article) {
        String imageUrl = article.getImageUrl();
        String content = article.getContent();
        boolean needUpdate = false;

        // 迁移封面图
        if (imageUrl != null && imageUrl.contains("/articles/draft/")) {
            String newUrl = moveFileToArticleDir(imageUrl, article.getId());
            if (newUrl != null) {
                article.setImageUrl(newUrl);
                needUpdate = true;
            }
        }

        // 迁移内容中的图片
        if (content != null && content.contains("/articles/draft/")) {
            // 收集所有draft图片URL
            Set<String> draftUrls = new HashSet<>();
            java.util.regex.Matcher htmlMatcher = java.util.regex.Pattern.compile("(https?://[^\"\\s]+/articles/draft/[^\"\\s]+)").matcher(content);
            while (htmlMatcher.find()) {
                draftUrls.add(htmlMatcher.group(1));
            }
            // 也匹配相对路径
            java.util.regex.Matcher relMatcher = java.util.regex.Pattern.compile("(/blog/uploadFile/articles/draft/[^\"\\s]+)").matcher(content);
            while (relMatcher.find()) {
                draftUrls.add(relMatcher.group(1));
            }

            // 逐个迁移并替换URL
            for (String draftUrl : draftUrls) {
                String newUrl = moveFileToArticleDir(draftUrl, article.getId());
                if (newUrl != null) {
                    content = content.replace(draftUrl, newUrl);
                    needUpdate = true;
                }
            }
            article.setContent(content);
        }

        if (needUpdate) {
            articleRepository.saveAndFlush(article);
        }
    }

    /**
     * 将文件从draft目录移动到文章目录
     * @return 新的URL，如果迁移失败返回null
     */
    private String moveFileToArticleDir(String oldUrl, Integer articleId) {
        try {
            // 提取文件名
            String fileName = oldUrl.substring(oldUrl.lastIndexOf("/") + 1);
            // 去掉签名参数（如果有）
            if (fileName.contains("?")) {
                fileName = fileName.substring(0, fileName.indexOf("?"));
            }
            String newCategory = "articles/" + articleId + "/";

            if (qiniuOssService.isEnabled() && oldUrl.startsWith("http")) {
                // OSS: 移动文件到新目录
                String oldKey = "articles/draft/" + fileName;
                String newKey = newCategory + fileName;

                qiniuOssService.move(oldKey, newKey);

                // 返回新URL（私有空间需要签名）
                String newUrl = qiniuOssService.getDomain() + newKey;
                return qiniuOssService.signUrl(newUrl);
            } else {
                // 本地存储：移动文件
                String oldPath = localPath + "articles/draft/" + fileName;
                String newDir = localPath + newCategory;
                String newPath = newDir + fileName;

                File oldFile = new File(oldPath);
                if (oldFile.exists()) {
                    File dir = new File(newDir);
                    if (!dir.exists()) dir.mkdirs();
                    if (oldFile.renameTo(new File(newPath))) {
                        return localUrl + newCategory + fileName;
                    }
                }
                return null;
            }
        } catch (Exception e) {
            log.error("迁移draft图片失败: {}", e.getMessage());
            return null;
        }
    }
}
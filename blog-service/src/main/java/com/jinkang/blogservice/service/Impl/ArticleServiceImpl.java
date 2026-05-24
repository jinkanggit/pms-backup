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
import com.jinkang.blogservice.util.FileUtils;
import com.jinkang.blogservice.util.PageUtil;
import com.jinkang.blogservice.util.WordCountUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.io.*;
import java.util.*;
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

    Map<Integer, Article> articleMap = new LinkedHashMap<>();

    @Override
    @PostConstruct
    public void init() {
        List<Article> articleList = articleRepository.findAll();
        try {
            for (Article article : articleList) {
                articleMap.put(article.getId(), article);
            }
            log.info("最近的十条文章已缓存完毕！");
        } catch (Exception e) {
            log.error("文章缓存加载失败！失败原因:{}", e.getMessage());
        }
    }

    @Override
    public PageResult<ArticleModel> getArticlePage(ArticleQuery articleQuery) {
        List<Article> allArticles = articleRepository.findAll();
        
        List<Article> filteredArticles = allArticles.stream()
                .filter(article -> {
                    if (!StrUtil.isBlank(articleQuery.getTitle()) && 
                        !article.getTitle().toLowerCase().contains(articleQuery.getTitle().toLowerCase())) {
                        return false;
                    }
                    if (articleQuery.getCategoryId() != null && 
                        !articleQuery.getCategoryId().equals(article.getCategoryId())) {
                        return false;
                    }
                    if (!StrUtil.isEmptyIfStr(articleQuery.getArtStatus()) && 
                        !articleQuery.getArtStatus().equals(article.getArtStatus())) {
                        return false;
                    }
                    return true;
                })
                .sorted(Comparator.comparing(Article::getUpdateTime).reversed())
                .collect(Collectors.toList());

        int offset = PageUtil.getOffset(articleQuery.getPage() <= 0 ? 0 : articleQuery.getPage() - 1, articleQuery.getSize()).intValue();
        int limit = articleQuery.getSize();
        
        List<Article> pageArticles = new ArrayList<>();
        for (int i = offset; i < Math.min(offset + limit, filteredArticles.size()); i++) {
            pageArticles.add(filteredArticles.get(i));
        }

        List<ArticleModel> articleModels = pageArticles.stream()
                .map(article -> transformArticle(article.getId(), article))
                .collect(Collectors.toList());

        return new PageResult<>(articleModels, Pageable.ofSize(articleQuery.getSize()), (long) filteredArticles.size());
    }

    @Override
    @Transactional
    public void saveOrUpdateArticle(ArticleQuery articleQuery) {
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
        article.setViews(0L);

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
            List<ArticleTagEntity> allTags = articleTagRepository.findAll();
            List<ArticleTagEntity> toDelete = allTags.stream()
                    .filter(t -> articleQuery.getArticleId().equals(t.getArticleId()))
                    .collect(Collectors.toList());
            articleTagRepository.deleteAll(toDelete);
        }

        Article saveArticle = articleRepository.saveAndFlush(article);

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
        this.init();
    }

    @Override
    public void updateArticle(ArticleQuery articleQuery) {
        Article article = new ObjectMapper().convertValue(articleQuery, Article.class);
        articleRepository.saveAndFlush(article);
        articleMap.put(article.getId(), article);
    }

    @Override
    public void deleteArticle(Integer articleId) {
        Optional<Article> articleOpt = articleRepository.findById(articleId);
        if (articleOpt.isPresent()) {
            Article article = articleOpt.get();
            String imageUrl = article.getImageUrl();
            if (imageUrl != null && !imageUrl.isEmpty()) {
                deleteFile(imageUrl);
            }
        }
        articleRepository.deleteById(articleId);
        articleMap.remove(articleId);
    }

    @Override
    public ArticleModel findById(Integer articleId) {
        Article article = articleMap.get(articleId);
        if (article == null) {
            Article art = articleRepository.getById(articleId);
            return transformArticle(articleId, art);
        }
        return transformArticle(articleId, article);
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

        Optional<Category> category = categroyRepository.findById(art.getCategoryId());
        articleModel.setCategoryName(category.isPresent() ? category.get().getCategoryName() : "");
        articleModel.setCommentableId(art.getCommentableId());
        articleModel.setTotalWords(art.getTotalWords());

        List<Tag> tagList = new ArrayList<>();
        List<ArticleTagEntity> allTags = articleTagRepository.findAll();
        List<Integer> tagIds = allTags.stream()
                .filter(t -> articleId.equals(t.getArticleId()))
                .map(ArticleTagEntity::getTagId)
                .collect(Collectors.toList());
        
        for (Integer tagId : tagIds) {
            Optional<Tag> tag = tagRepository.findById(tagId);
            tag.ifPresent(tagList::add);
        }

        articleModel.setTagList(tagList);
        articleModel.setTagNameList(tagList.stream().map(Tag::getTagName).collect(Collectors.toList()));
        return articleModel;
    }

    @Override
    public String uploadFile(MultipartFile file) {
        try {
            String md5 = FileUtils.getMd5(file.getInputStream());
            String extName = FileUtils.getExtName(file.getOriginalFilename());
            String fileName = md5 + extName;
            if (!exists(ARTICLE + fileName)) {
                upload(ARTICLE, fileName, file.getInputStream());
            }
            return getFileAccessUrl(ARTICLE + fileName);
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
}
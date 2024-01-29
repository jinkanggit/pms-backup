package com.jinkang.blogservice.service.Impl;

import cn.hutool.core.util.StrUtil;
import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.entity.*;
import com.jinkang.blogservice.enumerate.ArticleArtStatusEnum;
import com.jinkang.blogservice.model.*;
import com.jinkang.blogservice.query.ArticleQuery;
import com.jinkang.blogservice.query.CategoryQuery;
import com.jinkang.blogservice.repository.ArticleRepository;
import com.jinkang.blogservice.service.*;
import com.jinkang.blogservice.util.FileUtils;
import com.jinkang.blogservice.util.PageUtil;
import com.jinkang.blogservice.util.WordCountUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.group.GroupBy;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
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

    @PersistenceContext
    private EntityManager entityManager;

    @Resource
    private ArticleRepository articleRepository;

    @Resource
    private ArticleTagService articleTagService;

    @Resource
    private TagService tagService;

    @Resource
    private UserService userService;

    @Resource
    private CategoryService categoryService;

    JPAQueryFactory jpaQueryFactory;

    Map<Integer, Article> articleMap = new LinkedHashMap<>();

    public ArticleServiceImpl(EntityManager entityManager) {
        this.jpaQueryFactory = new JPAQueryFactory(entityManager);
    }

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
        QArticle qArticle = QArticle.article;
        QCategory qCategory = QCategory.category;
        QTag qTag = QTag.tag;
        QArticleTagEntity qArticleTagEntity = QArticleTagEntity.articleTagEntity;

        BooleanBuilder predicate = new BooleanBuilder();
        if (!StrUtil.isBlank(articleQuery.getTitle())) {
            predicate.and(qArticle.title.likeIgnoreCase("%" + articleQuery.getTitle() + "%"));
        }
        if (!StrUtil.isEmptyIfStr(articleQuery.getCategoryId())) {
            predicate.and(qArticle.categoryId.eq(articleQuery.getCategoryId()));
        }
        if (!StrUtil.isEmptyIfStr(articleQuery.getArtStatus())) {
            predicate.and(qArticle.artStatus.eq(articleQuery.getArtStatus()));
        }

        Collection<ArticleModel> articleModel = this.jpaQueryFactory.from(qArticle)
                .leftJoin(qArticleTagEntity).on(qArticle.Id.eq(qArticleTagEntity.articleId))
                .leftJoin(qCategory).on(qArticle.categoryId.eq(qCategory.categoryId))
                .leftJoin(qTag).on(qTag.Id.eq(qArticleTagEntity.tagId))
                .where(predicate)
                .orderBy(qArticle.updateTime.desc())
                .offset(PageUtil.getOffset(articleQuery.getPage(), articleQuery.getSize()))
                .limit(articleQuery.getSize())
                .transform(GroupBy.groupBy(qArticle.Id).as(
                        new QArticleModel(
                                qArticle.Id.as("articleId"),
                                qArticle.author,
                                qArticle.title,
                                qCategory.categoryName,
                                qArticle.content,
                                qArticle.views,
                                qArticle.totalWords,
                                qArticle.commentableId,
                                qArticle.artStatus,
                                qArticle.description,
                                qArticle.imageUrl,
                                GroupBy.list(qTag),
                                qArticle.createTime,
                                qArticle.updateTime
                        ))).values();

        long total = this.jpaQueryFactory.from(qArticle)
                .leftJoin(qArticleTagEntity).on(qArticle.Id.eq(qArticleTagEntity.articleId))
                .leftJoin(qCategory).on(qArticle.categoryId.eq(qCategory.categoryId))
                .leftJoin(qTag).on(qTag.Id.eq(qArticleTagEntity.tagId))
                .where(predicate).fetchCount();

        return new PageResult<>(new ArrayList<>(articleModel), Pageable.ofSize(articleQuery.getSize()), total);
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

        // 分类添加
        Category newCategory = null;
        CategoryQuery categoryQuery = new CategoryQuery();
        categoryQuery.setCategoryName(articleQuery.getCategoryName());
        newCategory = categoryService.getCategory(categoryQuery);
        if (newCategory == null && !(ArticleArtStatusEnum.DRAFT == articleQuery.getArtStatus())) {
            CategoryModel categoryModel = new CategoryModel();
            categoryModel.setCategoryName(articleQuery.getCategoryName());
            newCategory = categoryService.saveCategory(categoryModel);
        }

        article.setCategoryId(Objects.requireNonNull(newCategory).getCategoryId());
        article.setImageUrl(articleQuery.getImageUrl());
        article.setTotalWords(WordCountUtil.wordCount(articleQuery.getContent()));
        article.setCommentableId(0);
        article.setArtStatus(articleQuery.getArtStatus());

        // 标签添加
        List<String> tagNames = articleQuery.getTagNameList();
        List<Integer> tagIds = new ArrayList<>();
        if (tagNames.size() > 0) {
            for (String tagName : tagNames) {
                Tag tag = tagService.getTag(tagName);
                if (tag == null) {
                    TagModel tagModel = new TagModel();
                    tagModel.setTagName(tagName);
                    Tag newTag = tagService.saveTag(tagModel);
                    tagIds.add(newTag.getId());
                } else {
                    tagIds.add(tag.getId());
                }
            }
        }

        //删除标签跟文章的映射关系
        if (articleQuery.getArticleId() != null) {
            articleTagService.deletAtByArticleId(articleQuery.getArticleId());
        }

        // 添加文章
        Article saveArticle = articleRepository.saveAndFlush(article);

        // 添加标签和文章的映射关系
        if (tagIds.size() > 0) {
            List<ArticleTagModel> articleTagModelList = tagIds.stream().map(tagId -> ArticleTagModel.builder()
                            .ArticleId(saveArticle.getId())
                            .TagId(tagId).build())
                    .collect(Collectors.toList());
            try {
                articleTagService.batchAddTag(articleTagModelList);
            } catch (Exception e) {
                log.error("批量添加文章标签失败！" + e.getMessage());
            }
        }
//        articleMap.put(article.getId(), article);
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

        Optional<Category> category = categoryService.findById(art.getCategoryId());
        articleModel.setCategoryName(category.isPresent() ? category.get().getCategoryName() : "");
        articleModel.setCommentableId(art.getCommentableId());
        articleModel.setTotalWords(art.getTotalWords());

        List<Tag> tagList = new ArrayList<>();
        List<Integer> tagIds = articleTagService.findAllByArticleId(articleId);
        for (Integer tagId : tagIds) {
            Optional<Tag> tag = tagService.findTagById(tagId);
            tag.ifPresent(tagList::add);
        }

        articleModel.setTagList(tagList);
        articleModel.setTagNameList(tagList.stream().map(Tag::getTagName).collect(Collectors.toList()));
        return articleModel;
    }

    @Override
    public String uploadFile(MultipartFile file) {
        try {
            // 获取文件md5值
            String md5 = FileUtils.getMd5(file.getInputStream());
            // 获取文件扩展名
            String extName = FileUtils.getExtName(file.getOriginalFilename());
            // 重新生成文件名
            String fileName = md5 + extName;
            // 判断文件是否已存在
            if (!exists(ARTICLE + fileName)) {
                // 不存在则继续上传
                upload(ARTICLE, fileName, file.getInputStream());
            }

            // 返回文件访问路径
            return getFileAccessUrl(ARTICLE + fileName);

        } catch (Exception e) {
            e.printStackTrace();
            log.error("文件上传失败");
        }
        return null;
    }

    /**
     * 近一周发文数量
     *
     * @return
     */
    @Override
    public List<Map<String, Integer>> getArticleInLastWeek() {
        return articleRepository.getArticleInLastWeek();
    }

    /**
     * 判断文件是否存在
     */
    public Boolean exists(String filePath) {
        return new File(localPath + localUrl).exists();
    }

    /**
     * 获取文件访问Url
     */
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
        // 写入文件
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

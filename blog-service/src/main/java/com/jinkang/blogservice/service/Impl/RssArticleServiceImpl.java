package com.jinkang.blogservice.service.Impl;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.entity.RssArticle;
import com.jinkang.blogservice.entity.RssSource;
import com.jinkang.blogservice.model.RssArticleModel;
import com.jinkang.blogservice.query.RssArticleQuery;
import com.jinkang.blogservice.repository.RssArticleRepository;
import com.jinkang.blogservice.repository.RssSourceRepository;
import com.jinkang.blogservice.service.RssArticleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.persistence.criteria.Predicate;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Slf4j
public class RssArticleServiceImpl implements RssArticleService {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Resource
    private RssArticleRepository rssArticleRepository;

    @Resource
    private RssSourceRepository rssSourceRepository;

    @Override
    public PageResult<RssArticleModel> getArticlePage(RssArticleQuery query, int pageNum, int pageSize) {
        Sort sort = Sort.by(Sort.Direction.DESC, "publishedAt");
        PageRequest pageRequest = PageRequest.of(pageNum - 1, pageSize, sort);

        Specification<RssArticle> spec = buildSpecification(query);
        org.springframework.data.domain.Page<RssArticle> page = rssArticleRepository.findAll(spec, pageRequest);

        List<RssArticleModel> models = page.getContent().stream()
                .map(this::convertToModel)
                .collect(Collectors.toList());

        return new PageResult<>(models, pageRequest, page.getTotalElements());
    }

    @Override
    @Transactional
    public RssArticleModel getArticleById(Integer id) {
        Optional<RssArticle> articleOpt = rssArticleRepository.findById(id);
        if (!articleOpt.isPresent()) {
            throw new RuntimeException("文章不存在");
        }
        RssArticle article = articleOpt.get();
        // 自动标记为已读
        if (!article.getIsRead()) {
            article.setIsRead(true);
            rssArticleRepository.save(article);
        }
        return convertToModel(article);
    }

    @Override
    @Transactional
    public void markAsRead(Integer id) {
        Optional<RssArticle> articleOpt = rssArticleRepository.findById(id);
        articleOpt.ifPresent(article -> {
            article.setIsRead(true);
            rssArticleRepository.save(article);
        });
    }

    @Override
    @Transactional
    public void markAsUnread(Integer id) {
        Optional<RssArticle> articleOpt = rssArticleRepository.findById(id);
        articleOpt.ifPresent(article -> {
            article.setIsRead(false);
            rssArticleRepository.save(article);
        });
    }

    @Override
    @Transactional
    public void toggleStar(Integer id) {
        Optional<RssArticle> articleOpt = rssArticleRepository.findById(id);
        articleOpt.ifPresent(article -> {
            article.setIsStarred(!article.getIsStarred());
            rssArticleRepository.save(article);
        });
    }

    @Override
    @Transactional
    public void batchMarkAsRead(List<Integer> ids) {
        List<RssArticle> articles = rssArticleRepository.findAllById(ids);
        articles.forEach(article -> article.setIsRead(true));
        rssArticleRepository.saveAll(articles);
    }

    @Override
    public long getUnreadCount() {
        return rssArticleRepository.countByIsRead(false);
    }

    @Override
    public long getStarredCount() {
        return rssArticleRepository.countByIsStarred(true);
    }

    private Specification<RssArticle> buildSpecification(RssArticleQuery query) {
        return (root, criteriaQuery, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (query != null) {
                if (query.getSourceId() != null) {
                    predicates.add(cb.equal(root.get("sourceId"), query.getSourceId()));
                }
                if (query.getIsRead() != null) {
                    predicates.add(cb.equal(root.get("isRead"), query.getIsRead()));
                }
                if (query.getIsStarred() != null) {
                    predicates.add(cb.equal(root.get("isStarred"), query.getIsStarred()));
                }
                if (query.getKeyword() != null && !query.getKeyword().isEmpty()) {
                    String keyword = "%" + query.getKeyword() + "%";
                    String searchScope = query.getSearchScope();
                    if (searchScope == null || "title".equals(searchScope)) {
                        predicates.add(cb.like(root.get("title"), keyword));
                    } else if ("content".equals(searchScope)) {
                        predicates.add(cb.like(root.get("content"), keyword));
                    } else if ("all".equals(searchScope)) {
                        predicates.add(cb.or(
                                cb.like(root.get("title"), keyword),
                                cb.like(root.get("summary"), keyword),
                                cb.like(root.get("content"), keyword)
                        ));
                    } else {
                        predicates.add(cb.or(
                                cb.like(root.get("title"), keyword),
                                cb.like(root.get("summary"), keyword)
                        ));
                    }
                }
                if (query.getStartDate() != null && !query.getStartDate().isEmpty()) {
                    LocalDateTime startDate = LocalDate.parse(query.getStartDate(), DATE_FORMATTER).atStartOfDay();
                    predicates.add(cb.greaterThanOrEqualTo(root.get("publishedAt"), startDate));
                }
                if (query.getEndDate() != null && !query.getEndDate().isEmpty()) {
                    LocalDateTime endDate = LocalDate.parse(query.getEndDate(), DATE_FORMATTER).atTime(LocalTime.MAX);
                    predicates.add(cb.lessThanOrEqualTo(root.get("publishedAt"), endDate));
                }
                // 按文件夹筛选（需要先查出该文件夹下的所有源ID）
                if (query.getFolderId() != null) {
                    List<RssSource> sources = rssSourceRepository.findByFolderId(query.getFolderId());
                    List<Integer> sourceIds = sources.stream()
                            .map(RssSource::getId)
                            .collect(Collectors.toList());
                    if (!sourceIds.isEmpty()) {
                        predicates.add(root.get("sourceId").in(sourceIds));
                    } else {
                        // 文件夹下无源，返回空结果
                        predicates.add(cb.disjunction());
                    }
                }
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private RssArticleModel convertToModel(RssArticle article) {
        RssArticleModel model = new RssArticleModel();
        model.setId(article.getId());
        model.setSourceId(article.getSourceId());
        model.setGuid(article.getGuid());
        model.setTitle(article.getTitle());
        model.setLink(article.getLink());
        model.setAuthor(article.getAuthor());
        model.setSummary(article.getSummary());
        model.setContent(article.getContent());
        model.setThumbnailUrl(article.getThumbnailUrl());
        model.setIsRead(article.getIsRead());
        model.setIsStarred(article.getIsStarred());

        if (article.getPublishedAt() != null) {
            model.setPublishedAt(article.getPublishedAt().format(FORMATTER));
        }
        if (article.getCreateTime() != null) {
            model.setCreateTime(article.getCreateTime().format(FORMATTER));
        }

        // 获取源名称
        rssSourceRepository.findById(article.getSourceId())
                .ifPresent(source -> model.setSourceName(source.getName()));

        return model;
    }
}

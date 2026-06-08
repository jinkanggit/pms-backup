package com.jinkang.blogservice.service.Impl;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.entity.RssArticle;
import com.jinkang.blogservice.entity.RssSource;
import com.jinkang.blogservice.model.RssSourceModel;
import com.jinkang.blogservice.query.RssSourceQuery;
import com.jinkang.blogservice.repository.RssArticleRepository;
import com.jinkang.blogservice.repository.RssFolderRepository;
import com.jinkang.blogservice.repository.RssSourceRepository;
import com.jinkang.blogservice.service.RssSourceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.persistence.criteria.Predicate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Slf4j
public class RssSourceServiceImpl implements RssSourceService {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Resource
    private RssSourceRepository rssSourceRepository;

    @Resource
    private RssArticleRepository rssArticleRepository;

    @Resource
    private RssFolderRepository rssFolderRepository;

    @Override
    @Transactional
    public RssSourceModel createSource(RssSourceQuery query) {
        // 检查URL唯一性
        Optional<RssSource> existing = rssSourceRepository.findByFeedUrl(query.getFeedUrl());
        if (existing.isPresent()) {
            throw new RuntimeException("该订阅源URL已存在");
        }

        RssSource source = new RssSource();
        source.setName(query.getName() != null ? query.getName() : query.getFeedUrl());
        source.setFeedUrl(query.getFeedUrl());
        source.setFolderId(query.getFolderId());
        source.setFetchInterval(query.getFetchInterval() != null ? query.getFetchInterval() : 60);
        source.setEnabled(query.getEnabled() != null ? query.getEnabled() : true);
        source.setHealthStatus("NORMAL");

        rssSourceRepository.save(source);
        return convertToModel(source);
    }

    @Override
    @Transactional
    public RssSourceModel updateSource(RssSourceQuery query) {
        Optional<RssSource> sourceOpt = rssSourceRepository.findById(query.getId());
        if (!sourceOpt.isPresent()) {
            throw new RuntimeException("订阅源不存在");
        }

        RssSource source = sourceOpt.get();
        if (query.getName() != null) {
            source.setName(query.getName());
        }
        if (query.getFolderId() != null) {
            source.setFolderId(query.getFolderId());
        }
        if (query.getFetchInterval() != null) {
            source.setFetchInterval(query.getFetchInterval());
        }
        if (query.getEnabled() != null) {
            source.setEnabled(query.getEnabled());
        }

        rssSourceRepository.save(source);
        return convertToModel(source);
    }

    @Override
    @Transactional
    public void deleteSource(Integer id) {
        // 级联删除文章
        rssArticleRepository.deleteBySourceId(id);
        rssSourceRepository.deleteById(id);
    }

    @Override
    public RssSourceModel getSourceById(Integer id) {
        Optional<RssSource> sourceOpt = rssSourceRepository.findById(id);
        if (!sourceOpt.isPresent()) {
            throw new RuntimeException("订阅源不存在");
        }
        return convertToModel(sourceOpt.get());
    }

    @Override
    public PageResult<RssSourceModel> getSourcePage(RssSourceQuery query, int pageNum, int pageSize) {
        PageRequest pageRequest = PageRequest.of(pageNum - 1, pageSize, Sort.by(Sort.Direction.DESC, "id"));

        Specification<RssSource> spec = buildSpecification(query);
        org.springframework.data.domain.Page<RssSource> page = rssSourceRepository.findAll(spec, pageRequest);

        List<RssSourceModel> models = page.getContent().stream()
                .map(this::convertToModel)
                .collect(Collectors.toList());

        return new PageResult<>(models, pageRequest, page.getTotalElements());
    }

    private Specification<RssSource> buildSpecification(RssSourceQuery query) {
        return (root, criteriaQuery, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (query != null) {
                if (query.getFolderId() != null) {
                    predicates.add(cb.equal(root.get("folderId"), query.getFolderId()));
                }
                if (query.getHealthStatus() != null && !query.getHealthStatus().isEmpty()) {
                    predicates.add(cb.equal(root.get("healthStatus"), query.getHealthStatus()));
                }
                if (query.getEnabled() != null) {
                    predicates.add(cb.equal(root.get("enabled"), query.getEnabled()));
                }
                if (query.getKeyword() != null && !query.getKeyword().isEmpty()) {
                    String keyword = "%" + query.getKeyword() + "%";
                    predicates.add(cb.or(
                            cb.like(root.get("name"), keyword),
                            cb.like(root.get("feedUrl"), keyword)
                    ));
                }
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private RssSourceModel convertToModel(RssSource source) {
        RssSourceModel model = new RssSourceModel();
        model.setId(source.getId());
        model.setName(source.getName());
        model.setFeedUrl(source.getFeedUrl());
        model.setFolderId(source.getFolderId());
        model.setFetchInterval(source.getFetchInterval());
        model.setHealthStatus(source.getHealthStatus());
        model.setLastFetchStatus(source.getLastFetchStatus());
        model.setLastErrorMessage(source.getLastErrorMessage());
        model.setEnabled(source.getEnabled());

        if (source.getLastFetchTime() != null) {
            model.setLastFetchTime(source.getLastFetchTime().format(FORMATTER));
        }

        // 获取文件夹名称
        if (source.getFolderId() != null) {
            rssFolderRepository.findById(source.getFolderId())
                    .ifPresent(folder -> model.setFolderName(folder.getName()));
        }

        // 统计文章数
        model.setArticleCount(rssArticleRepository.countBySourceId(source.getId()));
        model.setUnreadCount(rssArticleRepository.countBySourceIdAndIsRead(source.getId(), false));

        if (source.getCreateTime() != null) {
            model.setCreateTime(source.getCreateTime().format(FORMATTER));
        }
        if (source.getUpdateTime() != null) {
            model.setUpdateTime(source.getUpdateTime().format(FORMATTER));
        }

        return model;
    }
}

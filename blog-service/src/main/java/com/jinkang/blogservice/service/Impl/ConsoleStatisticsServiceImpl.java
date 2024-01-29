package com.jinkang.blogservice.service.Impl;

import com.jinkang.blogservice.model.ConsoleTotalStatModel;
import com.jinkang.blogservice.repository.ArticleRepository;
import com.jinkang.blogservice.repository.CategroyRepository;
import com.jinkang.blogservice.repository.TagRepository;
import com.jinkang.blogservice.repository.UserRepository;
import com.jinkang.blogservice.service.*;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

@Service
public class ConsoleStatisticsServiceImpl implements ConsoleStatisticsService {

    @PersistenceContext
    private EntityManager entityManager;

    @Resource
    private ArticleRepository articleRepository;

    @Resource
    private ArticleTagService articleTagService;

    @Resource
    private TagService tagService;

    @Resource
    private TagRepository tagRepository;

    @Resource
    private UserService userService;

    @Resource
    private UserRepository userRepository;

    @Resource
    private CategoryService categoryService;

    @Resource
    private CategroyRepository categroyRepository;

    JPAQueryFactory jpaQueryFactory;

    public ConsoleStatisticsServiceImpl(EntityManager entityManager) {
        this.jpaQueryFactory = new JPAQueryFactory(entityManager);
    }

    /**
     * 首页总数统计
     *
     * @return consoleTotalStatModel
     */
    @Override
    public ConsoleTotalStatModel getTotalStat() {
        ConsoleTotalStatModel consoleTotalStatModel = new ConsoleTotalStatModel();
        consoleTotalStatModel.setArticleTotal(articleRepository.count());
        consoleTotalStatModel.setTagTotal(tagRepository.count());
        consoleTotalStatModel.setCategoryTotal(categroyRepository.count());
        consoleTotalStatModel.setUserTotal(userRepository.count());
        return consoleTotalStatModel;
    }


}

package com.jinkang.blogservice.service.Impl;

import com.jinkang.blogservice.enumerate.EventStatusEnum;
import com.jinkang.blogservice.model.ConsoleTotalStatModel;
import com.jinkang.blogservice.repository.AlbumRepository;
import com.jinkang.blogservice.repository.ArticleRepository;
import com.jinkang.blogservice.repository.BookmarkRepository;
import com.jinkang.blogservice.repository.CategroyRepository;
import com.jinkang.blogservice.repository.PersonalEventRepository;
import com.jinkang.blogservice.repository.PhotoRepository;
import com.jinkang.blogservice.repository.RssArticleRepository;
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

    @Resource
    private QiniuOssService qiniuOssService;

    @Resource
    private PersonalEventRepository personalEventRepository;

    @Resource
    private RssArticleRepository rssArticleRepository;

    @Resource
    private BookmarkRepository bookmarkRepository;

    @Resource
    private PhotoRepository photoRepository;

    @Resource
    private AlbumRepository albumRepository;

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
        consoleTotalStatModel.setOssEnabled(qiniuOssService.isEnabled());
        consoleTotalStatModel.setOssUsedMB(qiniuOssService.getUsedSpaceMB());
        consoleTotalStatModel.setOssTotalMB(qiniuOssService.getTotalSpaceMB());

        // 事务统计
        long eventPending = personalEventRepository.findByStatusAndIsDeletedFalse(EventStatusEnum.PENDING).size();
        long eventOverdue = personalEventRepository.findByStatusAndIsDeletedFalse(EventStatusEnum.OVERDUE).size();
        consoleTotalStatModel.setEventPending(eventPending);
        consoleTotalStatModel.setEventOverdue(eventOverdue);

        // RSS未读数
        long rssUnread = rssArticleRepository.countByIsRead(false);
        consoleTotalStatModel.setRssUnread(rssUnread);

        // 书签总数
        consoleTotalStatModel.setBookmarkTotal(bookmarkRepository.count());

        // 照片总数
        consoleTotalStatModel.setPhotoTotal(photoRepository.count());

        // 相册总数
        consoleTotalStatModel.setAlbumTotal((long) albumRepository.findByIsDeletedFalse().size());

        return consoleTotalStatModel;
    }


}

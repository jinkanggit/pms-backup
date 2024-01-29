package com.jinkang.blogservice.service.Impl;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.entity.Notice;
import com.jinkang.blogservice.entity.QNotice;
import com.jinkang.blogservice.model.NoticeModel;
import com.jinkang.blogservice.repository.NoticeRepository;
import com.jinkang.blogservice.service.NoticeService;
import com.jinkang.blogservice.util.PageUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;

@Service
public class NoticeServiceImpl implements NoticeService {

    @PersistenceContext
    private EntityManager entityManager;

    @Resource
    private NoticeRepository noticeRepository;

    @Override
    public Notice getNoticeById(Integer noticeId) {
        return noticeRepository.getById(noticeId);
    }

    @Override
    public PageResult<Notice> getNoticePage(PageRequest pageRequest) {
        JPAQueryFactory queryFactory = new JPAQueryFactory(entityManager);
        QNotice qNotice = QNotice.notice;

        List<Notice> list = queryFactory.selectFrom(qNotice)
                .offset(PageUtil.getOffset(pageRequest.getPageNumber(), pageRequest.getPageSize()))
                .limit(pageRequest.getPageSize())
                .orderBy(qNotice.updateTime.desc())
                .fetch();
        long total = queryFactory.selectFrom(qNotice).fetchCount();
        return new PageResult<>(list, pageRequest, total);
    }

    @Override
    public Notice saveNotice(NoticeModel notice) {
        Notice notice1 = new ObjectMapper().convertValue(notice, Notice.class);
        return noticeRepository.save(notice1);
    }

    @Override
    public Notice updateNotice(NoticeModel notice) {
        Notice notice1 = new ObjectMapper().convertValue(notice, Notice.class);
        return noticeRepository.saveAndFlush(notice1);
    }

    @Override
    public void deleteNotice(Integer noticeId) {
        noticeRepository.deleteById(noticeId);
    }

    @Override
    public List<Notice> getLastFiveNotice() {
        JPAQueryFactory queryFactory = new JPAQueryFactory(entityManager);
        QNotice qNotice = QNotice.notice;

        return queryFactory.selectFrom(qNotice).orderBy(qNotice.updateTime.asc())
                .limit(5).fetch();
    }

}

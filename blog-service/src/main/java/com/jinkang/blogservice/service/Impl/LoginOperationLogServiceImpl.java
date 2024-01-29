package com.jinkang.blogservice.service.Impl;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.entity.LoginOperationLog;
import com.jinkang.blogservice.entity.QLoginOperationLog;
import com.jinkang.blogservice.model.LoginOperationLogModel;
import com.jinkang.blogservice.repository.LoginOperationLogRepository;
import com.jinkang.blogservice.service.LoginOperationLogService;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;

@Service
@Slf4j
public class LoginOperationLogServiceImpl implements LoginOperationLogService {

    @PersistenceContext
    private EntityManager entityManager;

    @Resource
    private LoginOperationLogRepository loginOperationLogRepository;

    @Override
    public void saveOperationLog(LoginOperationLogModel loginOperationLogModel) {
        LoginOperationLog loginOperationLog = new LoginOperationLog();
        BeanUtils.copyProperties(loginOperationLogModel, loginOperationLog);
        loginOperationLogRepository.save(loginOperationLog);

    }

    @Override
    public PageResult<LoginOperationLog> getLoginOperationLogPage(PageRequest pageRequest) {
        JPAQueryFactory queryFactory = new JPAQueryFactory(entityManager);
        QLoginOperationLog qLoginOperationLog = QLoginOperationLog.loginOperationLog;

        List<LoginOperationLog> list = queryFactory.selectFrom(qLoginOperationLog)
                .offset(pageRequest.getPageNumber())
                .limit(pageRequest.getPageSize())
                .orderBy(qLoginOperationLog.updateTime.desc())
                .fetch();
        long total = queryFactory.selectFrom(qLoginOperationLog).fetchCount();

        return new PageResult<>(list, pageRequest, total);

    }
}

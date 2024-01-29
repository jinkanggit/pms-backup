package com.jinkang.blogservice.service.Impl;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.entity.OperationLog;
import com.jinkang.blogservice.entity.QOperationLog;
import com.jinkang.blogservice.model.OperationLogModel;
import com.jinkang.blogservice.repository.OperationLogRepository;
import com.jinkang.blogservice.service.OperationLogService;
import com.jinkang.blogservice.util.PageUtil;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;

@Service
public class OperationLogServiceImpl implements OperationLogService {

    @PersistenceContext
    private EntityManager entityManager;

    @Resource
    private OperationLogRepository operationLogRepository;

    @Override
    public OperationLog saveOperationLog(OperationLogModel operationLogModel) {
        OperationLog operationLog = new OperationLog();
        BeanUtils.copyProperties(operationLogModel, operationLog);
        return operationLogRepository.save(operationLog);
    }

    @Override
    public PageResult<OperationLog> getOperationLogPage(PageRequest pageRequest) {
        JPAQueryFactory queryFactory = new JPAQueryFactory(entityManager);
        QOperationLog qOperationLog = QOperationLog.operationLog;

        List<OperationLog> list = queryFactory.selectFrom(qOperationLog)
                .offset(PageUtil.getOffset(pageRequest.getPageNumber(), pageRequest.getPageSize()))
                .limit(pageRequest.getPageSize())
                .orderBy(qOperationLog.updateTime.desc())
                .fetch();
        long total = queryFactory.selectFrom(qOperationLog).fetchCount();

        return new PageResult<>(list, pageRequest, total);
    }
}

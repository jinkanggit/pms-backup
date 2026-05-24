package com.jinkang.blogservice.service.Impl;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.entity.OperationLog;
import com.jinkang.blogservice.model.OperationLogModel;
import com.jinkang.blogservice.repository.OperationLogRepository;
import com.jinkang.blogservice.service.OperationLogService;
import com.jinkang.blogservice.util.PageUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class OperationLogServiceImpl implements OperationLogService {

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
        List<OperationLog> allLogs = operationLogRepository.findAll();
        allLogs.sort(Comparator.comparing(OperationLog::getUpdateTime).reversed());
        
        int offset = PageUtil.getOffset((int) pageRequest.getPageNumber(), (int) pageRequest.getPageSize()).intValue();
        int limit = pageRequest.getPageSize();
        
        List<OperationLog> list = new ArrayList<>();
        for (int i = offset; i < Math.min(offset + limit, allLogs.size()); i++) {
            list.add(allLogs.get(i));
        }
        
        return new PageResult<>(list, pageRequest, allLogs.size());
    }
}
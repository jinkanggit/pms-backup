package com.jinkang.blogservice.service.Impl;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.entity.LoginOperationLog;
import com.jinkang.blogservice.model.LoginOperationLogModel;
import com.jinkang.blogservice.repository.LoginOperationLogRepository;
import com.jinkang.blogservice.service.LoginOperationLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class LoginOperationLogServiceImpl implements LoginOperationLogService {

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
        List<LoginOperationLog> allLogs = loginOperationLogRepository.findAll();
        
        int offset = pageRequest.getPageNumber() * pageRequest.getPageSize();
        int limit = pageRequest.getPageSize();
        
        List<LoginOperationLog> list = new ArrayList<>();
        for (int i = offset; i < Math.min(offset + limit, allLogs.size()); i++) {
            list.add(allLogs.get(i));
        }

        return new PageResult<>(list, pageRequest, allLogs.size());

    }
}
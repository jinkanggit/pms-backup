package com.jinkang.blogservice.service;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.entity.LoginOperationLog;
import com.jinkang.blogservice.model.LoginOperationLogModel;
import org.springframework.data.domain.PageRequest;

public interface LoginOperationLogService {

    /**
     * 添加登录日志
     *
     * @param loginOperationLog
     * @return
     */
    void saveOperationLog(LoginOperationLogModel loginOperationLog);

    /**
     * 登录日志列表（分页）
     *
     * @param pageRequest
     * @return
     */
    PageResult<LoginOperationLog> getLoginOperationLogPage(PageRequest pageRequest);
}

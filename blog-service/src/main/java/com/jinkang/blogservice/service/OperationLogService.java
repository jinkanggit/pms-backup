package com.jinkang.blogservice.service;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.entity.OperationLog;
import com.jinkang.blogservice.model.OperationLogModel;
import org.springframework.data.domain.PageRequest;

public interface OperationLogService {

    /**
     * 保存操作日志
     *
     * @param operationLogModel
     * @return
     */
    OperationLog saveOperationLog(OperationLogModel operationLogModel);

    /**
     * 操作日志列表（分页）
     *
     * @param pageRequest
     * @return
     */
    PageResult<OperationLog> getOperationLogPage(PageRequest pageRequest);
}

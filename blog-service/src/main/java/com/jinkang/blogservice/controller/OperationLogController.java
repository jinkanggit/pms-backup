package com.jinkang.blogservice.controller;

import com.jinkang.blogservice.config.page.PageBase;
import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.entity.LoginOperationLog;
import com.jinkang.blogservice.entity.OperationLog;
import com.jinkang.blogservice.query.PageRequestApi;
import com.jinkang.blogservice.service.LoginOperationLogService;
import com.jinkang.blogservice.service.OperationLogService;
import com.jinkang.blogservice.util.JsonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;

@Api(tags = "操作日志")
@RestController
@RequestMapping("/log")
public class OperationLogController {

    @Resource
    private LoginOperationLogService loginOperationLogService;

    @Resource
    private OperationLogService operationLogService;

    /**
     * 操作日志列表
     *
     * @param pageRequest
     * @return
     */
    @ApiOperation(value = "操作日志列表")
    @PostMapping("/operation/list")
    public JsonResult<Object> OperationLogListPage(@RequestBody @Valid PageRequestApi<PageBase> pageRequest) {
        PageResult<OperationLog> operationLogPage = operationLogService.getOperationLogPage(pageRequest.getBody().getPageRequest());
        return JsonResult.success(operationLogPage);
    }

    /**
     * 登录日志列表
     *
     * @param pageRequest
     * @return
     */
    @ApiOperation(value = "登录日志列表")
    @PostMapping("/login/list")
    public JsonResult<Object> LoginOperationLogListPage(@RequestBody @Valid PageRequestApi<PageBase> pageRequest) {
        PageResult<LoginOperationLog> loginOperationLogPage = loginOperationLogService.getLoginOperationLogPage(pageRequest.getBody().getPageRequest());
        return JsonResult.success(loginOperationLogPage);
    }

}
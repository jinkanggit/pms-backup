package com.jinkang.blogservice.controller;

import com.jinkang.blogservice.config.page.PageBase;
import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.entity.Notice;
import com.jinkang.blogservice.model.NoticeModel;
import com.jinkang.blogservice.query.PageRequestApi;
import com.jinkang.blogservice.service.NoticeService;
import com.jinkang.blogservice.util.JsonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.shiro.SecurityUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * 公告管理接口
 *
 * @author: KingKang
 * @create: 2021-11-23
 */
@Api(tags = "公告管理")
@RestController
@RequestMapping("/notice")
public class NoticeController {

    @Resource
    NoticeService noticeService;

    /**
     * 根据Id查询公告信息
     *
     * @param noticeId
     * @return
     */
    @ApiOperation(value = "公告列表")
    @GetMapping("/getNoticeById")
    public JsonResult<Object> getNoticeById(@RequestParam int noticeId) {
        Notice notice = noticeService.getNoticeById(noticeId);
        return JsonResult.success(notice);
    }

    /**
     * 分页查询列表
     *
     * @param pageRequest
     * @return
     */
    @ApiOperation(value = "公告列表")
    @PostMapping("list")
    public JsonResult<Object> listPage(@RequestBody @Valid PageRequestApi<PageBase> pageRequest) {
        PageResult<Notice> noticeList = noticeService.getNoticePage(pageRequest.getBody().getPageRequest());
        return JsonResult.success(noticeList);
    }

    /**
     * 添加公告
     *
     * @return
     */
    @ApiOperation(value = "添加公告")
    @PostMapping("/create")
    public JsonResult<Object> categoryCreate(@RequestBody @Valid NoticeModel notice) {
        String userName = (String) SecurityUtils.getSubject().getPrincipal();
        notice.setCreateBy(userName);
        Notice resultNotice = noticeService.saveNotice(notice);
        if (resultNotice == null) {
            return JsonResult.error("添加公告失败");
        }
        return JsonResult.success(resultNotice);
    }

    /**
     * 修改公告
     *
     * @return
     */
    @ApiOperation(value = "修改公告")
    @PostMapping("/update")
    public JsonResult<Object> categoryUpdate(@RequestBody @Valid NoticeModel notice) {
        Notice resultNotice = noticeService.updateNotice(notice);
        if (resultNotice == null) {
            return JsonResult.error("修改公告失败");
        }
        return JsonResult.success(resultNotice);
    }

    /**
     * 删除
     *
     * @return
     */
    @ApiOperation(value = "删除公告")
    @PostMapping("/delete")
    public JsonResult<Object> categoryDelete(int id) {
        noticeService.deleteNotice(id);
        return JsonResult.success();
    }

}


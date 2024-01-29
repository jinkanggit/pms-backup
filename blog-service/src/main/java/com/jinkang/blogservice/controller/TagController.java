package com.jinkang.blogservice.controller;

import com.jinkang.blogservice.config.page.PageBase;
import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.entity.Tag;
import com.jinkang.blogservice.model.TagModel;
import com.jinkang.blogservice.query.PageRequestApi;
import com.jinkang.blogservice.query.TagQuery;
import com.jinkang.blogservice.service.TagService;
import com.jinkang.blogservice.util.JsonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author: Jinkang
 * @create: 2023/01/09
 */
@Api(tags = "标签管理")
@RestController
@RequestMapping("/tag")
public class TagController {

    @Resource
    TagService tagService;

    /**
     * 分页查询列表
     *
     * @param pageRequest
     * @return
     */
    @ApiOperation(value = "标签列表")
    @PostMapping("list")
    public JsonResult<Object> listPage(@RequestBody @Valid PageRequestApi<PageBase> pageRequest) {
        PageResult<Tag> tagList = tagService.getTagPage(pageRequest.getBody().getPageRequest());
        return JsonResult.success(tagList);
    }

    /**
     * 添加标签
     *
     * @return
     */
    @ApiOperation(value = "添加标签")
    @PostMapping("/create")
    public JsonResult<Object> tagCreate(@RequestBody @Valid TagModel tag) {
        Tag rtTag = tagService.saveTag(tag);
        if (rtTag == null) {
            return JsonResult.error("添加公告失败");
        }
        return JsonResult.success();
    }

    /**
     * 批量添加标签,最多添加10个
     *
     * @param tags 以字符串的方式，以英文逗号隔开。例如：Java,C语言,Python
     * @return
     */
    @ApiOperation(value = "批量添加标签")
    @PostMapping("/batchCreate")
    public JsonResult<Object> batchCreate(@RequestBody @Valid Tag tags) {
        try {
            List<Tag> isStatus = tagService.batchAddTag(tags.getTagName());
            if (isStatus.size() == 0) {
                return JsonResult.error("批量插入失败！");
            }
        } catch (Exception e) {
            return JsonResult.error(e.getMessage());
        }
        return JsonResult.success();
    }

    /**
     * 批量删除标签
     *
     * @param ids
     * @return
     */
    @ApiOperation(value = "批量添加标签")
    @PostMapping("/batchDelete")
    public JsonResult<Object> batchDelete(@RequestBody Integer[] ids) {
        tagService.batchDelTag(Arrays.stream(ids).collect(Collectors.toList()));
        return JsonResult.success();
    }

    /**
     * 修改标签
     *
     * @return
     */
    @ApiOperation(value = "修改标签")
    @PutMapping("/update")
    public JsonResult<Object> tagUpdate(@RequestBody @Valid TagModel tag) {
        Tag rtTag = tagService.updateTag(tag);
        if (rtTag == null) {
            return JsonResult.error("修改标签失败");
        }
        return JsonResult.success();
    }

    /**
     * 删除
     *
     * @return
     */
    @ApiOperation(value = "删除标签")
    @DeleteMapping("/delete")
    public JsonResult<Object> tagDelete(int id) {
        tagService.deleteTag(id);
        return JsonResult.success();
    }

    /**
     * 根据名称查询
     *
     * @return
     */
    @ApiOperation(value = "根据名称查询标签")
    @PostMapping("/findTagsByName")
    public JsonResult<Object> findTagsByName(@RequestBody TagQuery tagQuery) {
        List<Tag> tagList = tagService.findTagByName(tagQuery.getTagName());
        return JsonResult.success(tagList);
    }
}


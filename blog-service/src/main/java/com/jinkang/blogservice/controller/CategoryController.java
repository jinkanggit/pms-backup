package com.jinkang.blogservice.controller;

import com.jinkang.blogservice.annotation.OperationLogSys;
import com.jinkang.blogservice.annotation.OperationType;
import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.entity.Category;
import com.jinkang.blogservice.model.CategoryModel;
import com.jinkang.blogservice.query.CategoryQuery;
import com.jinkang.blogservice.query.PageRequestApi;
import com.jinkang.blogservice.service.CategoryService;
import com.jinkang.blogservice.config.page.PageBase;
import com.jinkang.blogservice.util.JsonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * 分类管理接口
 *
 * @author: KingKang
 * @create: 2021-11-21
 */
@Api(tags = "分类管理")
@RestController
@RequestMapping("/category")
public class CategoryController {

    @Resource
    CategoryService categoryService;

    /**
     * 分页查询列表
     *
     * @param pageRequest
     * @return
     */
    @PostMapping("list")
    public JsonResult<Object> listPage(@RequestBody @Valid PageRequestApi<PageBase> pageRequest) {
        PageResult<Category> categoryList = categoryService.getCategoryPage(pageRequest.getBody().getPageRequest());
        return JsonResult.success(categoryList);
    }

    /**
     * 搜索文章分类
     *
     * @param bo
     * @return
     */
    @ApiOperation(value = "查询分类名称")
    @PostMapping("/getCategoryByName")
    @OperationLogSys(desc = "查询分类名称", operationType = OperationType.SELECT)
    public JsonResult<Object> getCategoryByName(@RequestBody @Valid CategoryQuery bo) {
        List<Category> categoriesByName = categoryService.getCategoriesByName(bo);
        return JsonResult.success(categoriesByName);
    }

    /**
     * 获取所有分类列表
     *
     * @return
     */
    @ApiOperation(value = "获取所有分类列表")
    @GetMapping("/findAllCategory")
    @OperationLogSys(desc = "获取所有分类列表", operationType = OperationType.SELECT)
    public JsonResult<Object> findAllCategory() {
        List<Category> categories = categoryService.findAllCategory();
        return JsonResult.success(categories);
    }

    /**
     * 获取分类树形结构
     *
     * @return
     */
    @ApiOperation(value = "获取分类树形结构")
    @GetMapping("/getCategoryTree")
    @OperationLogSys(desc = "获取分类树形结构", operationType = OperationType.SELECT)
    public JsonResult<Object> getCategoryTree() {
        Object tree = categoryService.getCategoryTree();
        return JsonResult.success(tree);
    }

    /**
     * 添加分类
     *
     * @return
     */
    @ApiOperation(value = "添加分类")
    @PostMapping("/create")
    @OperationLogSys(desc = "添加分类", operationType = OperationType.INSERT)
    public JsonResult<Object> categoryCreate(@RequestBody @Valid CategoryModel categoryModel) {
        Category category = categoryService.saveCategory(categoryModel);
        if (category == null) {
            return JsonResult.error("添加分类失败");
        }
        return JsonResult.success(category);
    }

    /**
     * 修改分类
     *
     * @return
     */
    @ApiOperation(value = "修改分类")
    @PostMapping("/update")
    @OperationLogSys(desc = "修改分类", operationType = OperationType.UPDATE)
    public JsonResult<Object> categoryUpdate(@RequestBody @Valid CategoryModel categoryModel) {
        Category category = categoryService.updateCategory(categoryModel);
        if (category == null) {
            return JsonResult.error("修改分类失败");
        }
        return JsonResult.success(category);
    }

    /**
     * 删除
     *
     * @return
     */
    @ApiOperation(value = "删除分类")
    @PostMapping("/delete")
    @OperationLogSys(desc = "删除分类", operationType = OperationType.DELETE)
    public JsonResult<Object> categoryDelete(int id) {
        categoryService.deleteCategory(id);
        return JsonResult.success();
    }

}

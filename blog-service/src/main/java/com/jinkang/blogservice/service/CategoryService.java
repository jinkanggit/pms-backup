package com.jinkang.blogservice.service;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.entity.Category;
import com.jinkang.blogservice.model.CategoryModel;
import com.jinkang.blogservice.query.CategoryQuery;
import com.jinkang.blogservice.service.Impl.CategoryServiceImp;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

public interface CategoryService {

    /**
     * 获取所有的分类（分页）
     *
     * @return
     */
    PageResult<Category> getCategoryPage(PageRequest pageRequest);

    /**
     * 新建分类
     *
     * @param category
     * @return
     */
    Category saveCategory(CategoryModel category);

    /**
     * 修改分类
     *
     * @param category
     * @return
     */
    Category updateCategory(CategoryModel category);

    /**
     * 删除分类
     *
     * @param categoryId
     */
    void deleteCategory(Integer categoryId);

    /**
     * 根据分类id查找分类
     *
     * @param categoryId
     * @return
     */
    Optional<Category> findById(Integer categoryId);

    Category getCategory(CategoryQuery query);

    //根据名称搜索文章分类
    List<Category> getCategoriesByName(CategoryQuery query);

    /**
     * 分类占比
     */
    List<CategoryServiceImp.ProportionOfCategories> getProportionOfCategories();

    /**
     * 获取所有分类列表
     *
     * @return
     */
    List<Category> findAllCategory();

    /**
     * 获取分类树形结构
     *
     * @return
     */
    Object getCategoryTree();
}

package com.jinkang.blogservice.service.Impl;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.dto.CategoryTreeDTO;
import com.jinkang.blogservice.entity.Article;
import com.jinkang.blogservice.entity.Category;
import com.jinkang.blogservice.model.CategoryModel;
import com.jinkang.blogservice.query.CategoryQuery;
import com.jinkang.blogservice.repository.ArticleRepository;
import com.jinkang.blogservice.repository.CategroyRepository;
import com.jinkang.blogservice.service.CategoryService;
import com.jinkang.blogservice.util.PageUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CategoryServiceImp implements CategoryService {

    @Resource
    private CategroyRepository categroyRepository;

    @Resource
    private ArticleRepository articleRepository;

    @Override
    public PageResult<Category> getCategoryPage(PageRequest pageRequest) {
        List<Category> allCategories = categroyRepository.findAll();
        int offset = PageUtil.getOffset((int) pageRequest.getPageNumber(), (int) pageRequest.getPageSize()).intValue();
        int limit = pageRequest.getPageSize();
        
        List<Category> list = new ArrayList<>();
        for (int i = offset; i < Math.min(offset + limit, allCategories.size()); i++) {
            list.add(allCategories.get(i));
        }
        
        return new PageResult<>(list, pageRequest, (long) allCategories.size());
    }

    @Override
    public Category saveCategory(CategoryModel category) {
        Category category1 = new ObjectMapper().convertValue(category, Category.class);
        return categroyRepository.save(category1);
    }

    @Override
    public Category updateCategory(CategoryModel category) {
        Category category1 = new ObjectMapper().convertValue(category, Category.class);
        return categroyRepository.saveAndFlush(category1);
    }

    @Override
    public void deleteCategory(Integer categoryId) {
        categroyRepository.deleteById(categoryId);
    }

    @Override
    public Optional<Category> findById(Integer categoryId) {
        return categroyRepository.findById(categoryId);
    }

    public Category getCategory(CategoryQuery query) {
        List<Category> allCategories = categroyRepository.findAll();
        for (Category category : allCategories) {
            if (query.getCategoryName().equals(category.getCategoryName())) {
                return category;
            }
        }
        return null;
    }

    @Override
    public List<Category> getCategoriesByName(CategoryQuery query) {
        List<Category> allCategories = categroyRepository.findAll();
        if (query.getCategoryName() == null || query.getCategoryName().trim().isEmpty()) {
            return allCategories;
        }
        String name = query.getCategoryName().toLowerCase();
        List<Category> result = new ArrayList<>();
        for (Category category : allCategories) {
            if (category.getCategoryName() != null && category.getCategoryName().toLowerCase().contains(name)) {
                result.add(category);
            }
        }
        return result;
    }

    @Override
    public List<ProportionOfCategories> getProportionOfCategories() {
        List<ProportionOfCategories> result = new ArrayList<>();
        List<Category> categories = categroyRepository.findAll();

        List<Article> allArticles = articleRepository.findAll();
        Map<Integer, Long> categoryCountMap = allArticles.stream()
            .filter(a -> a.getCategoryId() != null)
            .collect(Collectors.groupingBy(Article::getCategoryId, Collectors.counting()));

        for (Category category : categories) {
            ProportionOfCategories item = new ProportionOfCategories();
            item.setName(category.getCategoryName());
            item.setValue(categoryCountMap.getOrDefault(category.getCategoryId(), 0L));
            result.add(item);
        }

        return result;
    }

    @Override
    public List<Category> findAllCategory() {
        return categroyRepository.findAll();
    }

    @Override
    public Object getCategoryTree() {
        List<Category> allCategories = findAllCategory();

        List<CategoryTreeDTO> rootList = new ArrayList<>();
        CategoryTreeDTO root = new CategoryTreeDTO(0, "root", -1);
        root.setChildren(buildChildren(allCategories, 0));
        rootList.add(root);

        return root;
    }

    private List<CategoryTreeDTO> buildChildren(List<Category> allCategories, Integer parentId) {
        List<CategoryTreeDTO> children = new ArrayList<>();

        for (Category category : allCategories) {
            Integer catParentId = category.getParentCategoryId();
            if (catParentId == null) {
                catParentId = 0;
            }

            if (catParentId.equals(parentId)) {
                CategoryTreeDTO dto = new CategoryTreeDTO(category.getCategoryId(), category.getCategoryName(), parentId);
                dto.setChildren(buildChildren(allCategories, category.getCategoryId()));
                children.add(dto);
            }
        }

        return children;
    }

    @Data
    public static class ProportionOfCategories {
        private String name;
        private Long value;
    }
}
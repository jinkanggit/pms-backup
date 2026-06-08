package com.jinkang.blogservice.service.Impl;

import cn.hutool.core.lang.Assert;
import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.entity.ArticleTagEntity;
import com.jinkang.blogservice.entity.Tag;
import com.jinkang.blogservice.model.StatisticsWordCloudVO;
import com.jinkang.blogservice.model.TagModel;
import com.jinkang.blogservice.repository.ArticleTagRepository;
import com.jinkang.blogservice.repository.TagRepository;
import com.jinkang.blogservice.service.TagService;
import com.jinkang.blogservice.util.PageUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class TagServiceImpl implements TagService {

    @Resource
    private TagRepository tagRepository;

    @Resource
    private ArticleTagRepository articleTagRepository;

    @Override
    public PageResult<Tag> getTagPage(PageRequest page) {
        List<Tag> allTags = tagRepository.findAll();
        int offset = PageUtil.getOffset((int) page.getPageNumber(), (int) page.getPageSize()).intValue();
        int limit = page.getPageSize();
        
        List<Tag> query = new ArrayList<>();
        for (int i = offset; i < Math.min(offset + limit, allTags.size()); i++) {
            query.add(allTags.get(i));
        }
        
        long total = allTags.size();
        return new PageResult(query, page, total);
    }

    @Override
    public Tag saveTag(TagModel tag) {
        Tag tag1 = new ObjectMapper().convertValue(tag, Tag.class);
        return tagRepository.save(tag1);
    }

    @Override
    public Tag updateTag(TagModel tag) {
        Tag tag1 = new ObjectMapper().convertValue(tag, Tag.class);
        return tagRepository.saveAndFlush(tag1);
    }

    @Override
    public void deleteTag(Integer tagId) {
        tagRepository.deleteById(tagId);
    }

    @Override
    public List<Tag> batchAddTag(String tags) throws Exception {
        String[] splitTag = tags.split(",");
        if (splitTag.length > 10) {
            throw new Exception("标签已存在或超过添加标签的限制！");
        }
        List<Tag> idList = new ArrayList<>();
        for (String tagName : splitTag) {
            if (findTagByName(tagName).isEmpty()) {
                Tag newTag = new Tag();
                newTag.setTagName(tagName.trim());
                idList.add(newTag);
            }
        }
        return tagRepository.saveAll(idList);
    }

    @Override
    public void batchDelTag(List<Integer> ids) {
        Assert.notEmpty(ids, "ids is Empty!");
        for (Integer id : ids) {
            if (tagRepository.existsById(id)) {
                tagRepository.deleteById(id);
            }
        }
    }

    @Override
    public Tag getTag(String tagName) {
        Assert.notBlank(tagName, "tagName is required!");
        List<Tag> tags = tagRepository.findAll();
        for (Tag tag : tags) {
            if (tagName.equals(tag.getTagName())) {
                return tag;
            }
        }
        return null;
    }

    @Override
    public List<StatisticsWordCloudVO> getWordCloud() {
        List<StatisticsWordCloudVO> list = new ArrayList<>();
        List<Tag> tags = tagRepository.findAll();

        // 预定义一组美观的颜色
        String[] colors = {
            "#409EFF", "#67C23A", "#E6A23C", "#F56C6C", "#909399",
            "#00D1B2", "#7952B3", "#FF6B6B", "#4ECDC4", "#45B7D1",
            "#96CEB4", "#FFEAA7", "#DDA0DD", "#98D8C8", "#F7DC6F"
        };

        // 统计每个标签的文章数量
        List<ArticleTagEntity> allArticleTags = articleTagRepository.findAll();
        Map<Integer, Long> tagCountMap = allArticleTags.stream()
            .collect(Collectors.groupingBy(ArticleTagEntity::getTagId, Collectors.counting()));

        for (int i = 0; i < tags.size(); i++) {
            Tag t = tags.get(i);
            long count = tagCountMap.getOrDefault(t.getId(), 0L);

            StatisticsWordCloudVO cloud = new StatisticsWordCloudVO();
            String color = colors[i % colors.length];
            cloud.setTagName(t.getTagName());
            cloud.setColor(color);
            int r = Integer.parseInt(color.substring(1, 3), 16);
            int g = Integer.parseInt(color.substring(3, 5), 16);
            int b = Integer.parseInt(color.substring(5, 7), 16);
            cloud.setBgColor(String.format("rgba(%d, %d, %d, 0.12)", r, g, b));
            cloud.setValue(String.valueOf(count));
            list.add(cloud);
        }

        return list;
    }

    @Override
    public List<Tag> findTagByName(String tagName) {
        List<Tag> allTags = tagRepository.findAll();
        if (tagName == null || tagName.trim().isEmpty()) {
            return allTags;
        }
        return allTags.stream()
                .filter(t -> t.getTagName() != null && t.getTagName().toLowerCase().startsWith(tagName.toLowerCase()))
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Tag> findTagById(Integer tagId) {
        return tagRepository.findById(tagId);
    }

}
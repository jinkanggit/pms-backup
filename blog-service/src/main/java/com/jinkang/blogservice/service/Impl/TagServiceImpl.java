package com.jinkang.blogservice.service.Impl;

import cn.hutool.core.lang.Assert;
import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.entity.Tag;
import com.jinkang.blogservice.model.StatisticsWordCloudVO;
import com.jinkang.blogservice.model.TagModel;
import com.jinkang.blogservice.repository.TagRepository;
import com.jinkang.blogservice.service.TagService;
import com.jinkang.blogservice.util.PageUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Collectors;

@Service
public class TagServiceImpl implements TagService {

    @Resource
    private TagRepository tagRepository;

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

        for (Tag t : tags) {
            int n = ((int) (Math.random() * (100 - 0))) + 0;
            StatisticsWordCloudVO cloud = new StatisticsWordCloudVO();
            Random rng = new Random();
            int red = rng.nextInt(256);
            int green = rng.nextInt(256);
            int blue = rng.nextInt(256);
            String colorString = String.format("rgb(%d, %d, %d, %.2f)", red, green, blue, 0.12f);

            cloud.setBgColor(colorString);
            cloud.setTagName(t.getTagName());
            String hexColor = String.format("#%02X%02X%02X", red, green, blue);
            cloud.setColor(hexColor);
            cloud.setValue(String.valueOf(n));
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
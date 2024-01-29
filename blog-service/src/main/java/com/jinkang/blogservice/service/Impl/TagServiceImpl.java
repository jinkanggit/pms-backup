package com.jinkang.blogservice.service.Impl;

import cn.hutool.core.lang.Assert;
import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.entity.QTag;
import com.jinkang.blogservice.entity.Tag;
import com.jinkang.blogservice.model.StatisticsWordCloudVO;
import com.jinkang.blogservice.model.TagModel;
import com.jinkang.blogservice.repository.TagRepository;
import com.jinkang.blogservice.service.TagService;
import com.jinkang.blogservice.util.PageUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@Service
public class TagServiceImpl implements TagService {

    @PersistenceContext
    private EntityManager entityManager;

    @Resource
    private TagRepository tagRepository;

    @Override
    public PageResult<Tag> getTagPage(PageRequest page) {
        JPAQueryFactory queryFactory = new JPAQueryFactory(entityManager);
        QTag qTag = QTag.tag;

        List<Tag> query = queryFactory.selectFrom(qTag)
                .limit(page.getPageSize())
                .offset(PageUtil.getOffset(page.getPageNumber(), page.getPageSize()))
                .orderBy(qTag.updateTime.desc()).fetch();
        long total = queryFactory.selectFrom(qTag).fetchCount();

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
            if (findTagByName(tagName) == null) {
                idList.add(Tag.builder().tagName(tagName).build());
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

        JPAQueryFactory queryFactory = new JPAQueryFactory(entityManager);
        QTag qTag = QTag.tag;

        return queryFactory.selectFrom(qTag)
                .where(qTag.tagName.eq(tagName))
                .orderBy(qTag.updateTime.desc())
                .fetchOne();
    }

    @Override
    public List<StatisticsWordCloudVO> getWordCloud() {
        List<StatisticsWordCloudVO> list = new ArrayList<>();
        //获取全部标签
        List<Tag> tags = tagRepository.findAll();

        tags.forEach(t -> {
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
        });

        return list;
    }

    @Override
    public List<Tag> findTagByName(String tagName) {
        JPAQueryFactory queryFactory = new JPAQueryFactory(entityManager);
        QTag qTag = QTag.tag;

        BooleanBuilder builder = new BooleanBuilder();

        if (StringUtils.isNotBlank(tagName)) {
            builder.and(qTag.tagName.likeIgnoreCase(tagName + "%"));
        }

        return queryFactory.selectFrom(qTag)
                .where(builder)
                .orderBy(qTag.updateTime.desc())
                .fetch();
    }

    @Override
    public Optional<Tag> findTagById(Integer tagId) {
        return tagRepository.findById(tagId);
    }

}

package com.jinkang.blogservice.service;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.entity.Tag;
import com.jinkang.blogservice.model.StatisticsWordCloudVO;
import com.jinkang.blogservice.model.TagModel;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

/**
 * author: Jinking
 * create: 2023/01/09
 */
public interface TagService {

    /**
     * 获取所有的标签（分页）
     *
     * @return
     */
    PageResult<Tag> getTagPage(PageRequest pageRequest);

    /**
     * 获取所有的标签根据TagName
     *
     * @return
     */
    List<Tag> findTagByName(String tagName);

    /**
     * 获取所有的标签根据TagId
     *
     * @return
     */
    Optional<Tag> findTagById(Integer tagId);

    /**
     * 新建标签
     *
     * @param tag
     * @return
     */
    Tag saveTag(TagModel tag);

    /**
     * 修改标签
     *
     * @param tag
     * @return
     */
    Tag updateTag(TagModel tag);

    /**
     * 删除标签
     *
     * @param tagId
     */
    void deleteTag(Integer tagId);

    /**
     * 批量添加
     *
     * @param tags
     * @return
     */
    List<Tag> batchAddTag(String tags) throws Exception;

    /**
     * 批量删除标签
     *
     * @param ids
     * @return
     */
    void batchDelTag(List<Integer> ids);

    /**
     * 根据标签查找
     *
     * @param tagName
     * @return
     */
    Tag getTag(String tagName);

    /**
     * 获取云词数据
     *
     * @return
     */
    List<StatisticsWordCloudVO> getWordCloud();

}


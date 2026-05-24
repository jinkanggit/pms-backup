package com.jinkang.blogservice.service.Impl;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.entity.Notice;
import com.jinkang.blogservice.model.NoticeModel;
import com.jinkang.blogservice.repository.NoticeRepository;
import com.jinkang.blogservice.service.NoticeService;
import com.jinkang.blogservice.util.PageUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class NoticeServiceImpl implements NoticeService {

    @Resource
    private NoticeRepository noticeRepository;

    @Override
    public Notice getNoticeById(Integer noticeId) {
        return noticeRepository.getById(noticeId);
    }

    @Override
    public PageResult<Notice> getNoticePage(PageRequest pageRequest) {
        List<Notice> allNotices = noticeRepository.findAll();
        allNotices.sort(Comparator.comparing(Notice::getUpdateTime).reversed());

        int offset = PageUtil.getOffset((int) pageRequest.getPageNumber(), (int) pageRequest.getPageSize()).intValue();
        int limit = pageRequest.getPageSize();

        List<Notice> list = new ArrayList<>();
        for (int i = offset; i < Math.min(offset + limit, allNotices.size()); i++) {
            Notice notice = allNotices.get(i);
            notice.setNoticeContent(extractTextFromJson(notice.getNoticeContent()));
            list.add(notice);
        }

        return new PageResult<>(list, pageRequest, allNotices.size());
    }

    @Override
    public Notice saveNotice(NoticeModel notice) {
        Notice notice1 = new ObjectMapper().convertValue(notice, Notice.class);
        return noticeRepository.save(notice1);
    }

    @Override
    public Notice updateNotice(NoticeModel notice) {
        Notice notice1 = new ObjectMapper().convertValue(notice, Notice.class);
        return noticeRepository.saveAndFlush(notice1);
    }

    @Override
    public void deleteNotice(Integer noticeId) {
        noticeRepository.deleteById(noticeId);
    }

    @Override
    public List<Notice> getLastFiveNotice() {
        List<Notice> allNotices = noticeRepository.findAll();
        allNotices.sort(Comparator.comparing(Notice::getUpdateTime));

        List<Notice> result = new ArrayList<>();
        int count = Math.min(5, allNotices.size());
        for (int i = 0; i < count; i++) {
            Notice notice = allNotices.get(i);
            notice.setNoticeContent(extractTextFromJson(notice.getNoticeContent()));
            result.add(notice);
        }
        return result;
    }

    private String extractTextFromJson(String content) {
        if (content == null || content.isEmpty()) {
            return content;
        }
        try {
            content = content.trim();
            if (content.startsWith("[")) {
                com.alibaba.fastjson.JSONArray array = com.alibaba.fastjson.JSONArray.parseArray(content);
                StringBuilder text = new StringBuilder();
                extractTextFromNodes(array, text);
                return text.toString().trim();
            }
            if (content.startsWith("{")) {
                com.alibaba.fastjson.JSONObject json = com.alibaba.fastjson.JSONObject.parseObject(content);
                if (json.containsKey("children")) {
                    StringBuilder text = new StringBuilder();
                    com.alibaba.fastjson.JSONArray children = json.getJSONArray("children");
                    if (children != null) {
                        for (int i = 0; i < children.size(); i++) {
                            com.alibaba.fastjson.JSONObject child = children.getJSONObject(i);
                            if (child != null && child.containsKey("text")) {
                                text.append(child.getString("text"));
                            }
                        }
                    }
                    return text.toString().trim();
                }
                if (json.containsKey("text")) {
                    return json.getString("text");
                }
            }
        } catch (Exception e) {
        }
        return content;
    }

    private void extractTextFromNodes(com.alibaba.fastjson.JSONArray nodes, StringBuilder text) {
        if (nodes == null) {
            return;
        }
        for (int i = 0; i < nodes.size(); i++) {
            com.alibaba.fastjson.JSONObject node = nodes.getJSONObject(i);
            if (node != null) {
                if (node.containsKey("children")) {
                    com.alibaba.fastjson.JSONArray children = node.getJSONArray("children");
                    if (children != null) {
                        for (int j = 0; j < children.size(); j++) {
                            com.alibaba.fastjson.JSONObject child = children.getJSONObject(j);
                            if (child != null) {
                                if (child.containsKey("text")) {
                                    text.append(child.getString("text"));
                                }
                                if (child.containsKey("children")) {
                                    extractTextFromNodes(convertToArray(child.get("children")), text);
                                }
                            }
                        }
                    }
                }
                if (node.containsKey("text")) {
                    text.append(node.getString("text"));
                }
            }
            if (isBlockNode(node) && i < nodes.size() - 1) {
                text.append("\n");
            }
        }
    }

    private boolean isBlockNode(com.alibaba.fastjson.JSONObject node) {
        if (node == null) {
            return false;
        }
        String type = node.getString("type");
        return "paragraph".equals(type) || "header1".equals(type) || "header2".equals(type)
                || "header3".equals(type) || "header4".equals(type) || "header5".equals(type)
                || "blockquote".equals(type) || "code-block".equals(type);
    }

    private com.alibaba.fastjson.JSONArray convertToArray(Object obj) {
        if (obj instanceof com.alibaba.fastjson.JSONArray) {
            return (com.alibaba.fastjson.JSONArray) obj;
        }
        com.alibaba.fastjson.JSONArray result = new com.alibaba.fastjson.JSONArray();
        if (obj != null) {
            result.add(obj);
        }
        return result;
    }

}
package com.jinkang.blogservice.service.Impl;

import com.jinkang.blogservice.entity.RssFolder;
import com.jinkang.blogservice.model.RssFolderModel;
import com.jinkang.blogservice.repository.RssFolderRepository;
import com.jinkang.blogservice.repository.RssSourceRepository;
import com.jinkang.blogservice.service.RssFolderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Slf4j
public class RssFolderServiceImpl implements RssFolderService {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Resource
    private RssFolderRepository rssFolderRepository;

    @Resource
    private RssSourceRepository rssSourceRepository;

    @Override
    @Transactional
    public RssFolder createFolder(RssFolderModel model) {
        RssFolder folder = new RssFolder();
        folder.setName(model.getName());
        folder.setParentId(model.getParentId());
        folder.setSortOrder(model.getSortOrder() != null ? model.getSortOrder() : 0);
        return rssFolderRepository.save(folder);
    }

    @Override
    @Transactional
    public RssFolder updateFolder(RssFolderModel model) {
        Optional<RssFolder> folderOpt = rssFolderRepository.findById(model.getId());
        if (!folderOpt.isPresent()) {
            throw new RuntimeException("文件夹不存在");
        }
        RssFolder folder = folderOpt.get();
        if (model.getName() != null) {
            folder.setName(model.getName());
        }
        if (model.getParentId() != null) {
            folder.setParentId(model.getParentId());
        }
        if (model.getSortOrder() != null) {
            folder.setSortOrder(model.getSortOrder());
        }
        return rssFolderRepository.save(folder);
    }

    @Override
    @Transactional
    public void deleteFolder(Integer id) {
        // 将子文件夹重分配到父级
        Optional<RssFolder> folderOpt = rssFolderRepository.findById(id);
        if (folderOpt.isPresent()) {
            RssFolder folder = folderOpt.get();
            List<RssFolder> children = rssFolderRepository.findByParentId(id);
            for (RssFolder child : children) {
                child.setParentId(folder.getParentId());
                rssFolderRepository.save(child);
            }

            // 将该文件夹下的源移到根级别（folderId设为null）
            List sources = rssSourceRepository.findByFolderId(id);
            for (Object source : sources) {
                com.jinkang.blogservice.entity.RssSource s = (com.jinkang.blogservice.entity.RssSource) source;
                s.setFolderId(null);
                rssSourceRepository.save(s);
            }

            rssFolderRepository.deleteById(id);
        }
    }

    @Override
    public List<RssFolder> findAllFolders() {
        return rssFolderRepository.findAllByOrderBySortOrderAsc();
    }

    @Override
    public List<RssFolderModel> getFolderTree() {
        List<RssFolder> allFolders = rssFolderRepository.findAllByOrderBySortOrderAsc();
        List<RssFolderModel> models = allFolders.stream()
                .map(this::convertToModel)
                .collect(Collectors.toList());

        // 构建树形结构
        return buildTree(models, null);
    }

    private List<RssFolderModel> buildTree(List<RssFolderModel> allModels, Integer parentId) {
        return allModels.stream()
                .filter(m -> {
                    if (parentId == null) {
                        return m.getParentId() == null;
                    }
                    return parentId.equals(m.getParentId());
                })
                .peek(m -> m.setChildren(buildTree(allModels, m.getId())))
                .collect(Collectors.toList());
    }

    private RssFolderModel convertToModel(RssFolder folder) {
        RssFolderModel model = new RssFolderModel();
        model.setId(folder.getId());
        model.setName(folder.getName());
        model.setParentId(folder.getParentId());
        model.setSortOrder(folder.getSortOrder());
        model.setSourceCount(rssSourceRepository.findByFolderId(folder.getId()).size());
        if (folder.getCreateTime() != null) {
            model.setCreateTime(folder.getCreateTime().format(FORMATTER));
        }
        if (folder.getUpdateTime() != null) {
            model.setUpdateTime(folder.getUpdateTime().format(FORMATTER));
        }
        return model;
    }
}

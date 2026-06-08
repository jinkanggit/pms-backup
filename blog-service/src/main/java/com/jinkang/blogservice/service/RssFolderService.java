package com.jinkang.blogservice.service;

import com.jinkang.blogservice.entity.RssFolder;
import com.jinkang.blogservice.model.RssFolderModel;

import java.util.List;

/**
 * RSS文件夹服务接口
 */
public interface RssFolderService {

    RssFolder createFolder(RssFolderModel model);

    RssFolder updateFolder(RssFolderModel model);

    void deleteFolder(Integer id);

    List<RssFolder> findAllFolders();

    List<RssFolderModel> getFolderTree();
}

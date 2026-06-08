package com.jinkang.blogservice.service;

import com.jinkang.blogservice.model.RssOpmlImportModel;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;

/**
 * OPML导入导出服务接口
 */
public interface RssOpmlService {

    RssOpmlImportModel importOpml(MultipartFile file);

    void exportOpml(HttpServletResponse response);
}

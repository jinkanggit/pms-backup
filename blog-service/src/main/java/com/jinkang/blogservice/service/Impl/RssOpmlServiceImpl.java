package com.jinkang.blogservice.service.Impl;

import com.jinkang.blogservice.entity.RssFolder;
import com.jinkang.blogservice.entity.RssSource;
import com.jinkang.blogservice.model.RssOpmlImportModel;
import com.jinkang.blogservice.repository.RssFolderRepository;
import com.jinkang.blogservice.repository.RssSourceRepository;
import com.jinkang.blogservice.service.RssOpmlService;
import com.rometools.opml.feed.opml.Attribute;
import com.rometools.opml.feed.opml.Opml;
import com.rometools.opml.feed.opml.Outline;
import com.rometools.rome.io.WireFeedInput;
import com.rometools.rome.io.WireFeedOutput;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.xml.sax.InputSource;

@Service
@Slf4j
public class RssOpmlServiceImpl implements RssOpmlService {

    @Resource
    private RssSourceRepository rssSourceRepository;

    @Resource
    private RssFolderRepository rssFolderRepository;

    @Override
    @Transactional
    public RssOpmlImportModel importOpml(MultipartFile file) {
        RssOpmlImportModel result = new RssOpmlImportModel();
        result.setTotalCount(0);
        result.setCreatedCount(0);
        result.setDuplicateCount(0);
        result.setFailedUrls(new ArrayList<>());

        try (InputStream is = file.getInputStream()) {
            WireFeedInput input = new WireFeedInput();
            InputSource inputSource = new InputSource(new InputStreamReader(is, "UTF-8"));
            Opml opml = (Opml) input.build(inputSource);

            List<Outline> outlines = opml.getOutlines();
            importOutlines(outlines, null, result);

            log.info("OPML导入完成：总计{}个，新建{}个，重复{}个，失败{}个",
                    result.getTotalCount(), result.getCreatedCount(),
                    result.getDuplicateCount(), result.getFailedUrls().size());

        } catch (Exception e) {
            log.error("OPML导入失败: {}", e.getMessage(), e);
            throw new RuntimeException("OPML文件解析失败: " + e.getMessage());
        }

        return result;
    }

    @Override
    public void exportOpml(HttpServletResponse response) {
        try {
            Opml opml = new Opml();
            opml.setFeedType("opml_2.0");
            opml.setTitle("RSS订阅导出");
            opml.setCreated(new Date());

            List<Outline> outlines = new ArrayList<>();

            // 获取所有文件夹
            List<RssFolder> folders = rssFolderRepository.findAllByOrderBySortOrderAsc();

            // 构建文件夹Outline
            for (RssFolder folder : folders) {
                if (folder.getParentId() == null) {
                    Outline folderOutline = new Outline();
                    folderOutline.setText(folder.getName());
                    folderOutline.setTitle(folder.getName());
                    folderOutline.setChildren(buildFolderOutlines(folder.getId(), folders));
                    outlines.add(folderOutline);
                }
            }

            // 添加不在文件夹中的源
            List<RssSource> allSources = rssSourceRepository.findAll();
            for (RssSource source : allSources) {
                if (source.getFolderId() == null) {
                    outlines.add(createSourceOutline(source));
                }
            }

            opml.setOutlines(outlines);

            // 设置响应头
            response.setContentType("application/xml; charset=UTF-8");
            String filename = URLEncoder.encode("rss_subscriptions.opml", "UTF-8");
            response.setHeader("Content-Disposition", "attachment; filename=" + filename);

            OutputStream os = response.getOutputStream();
            WireFeedOutput output = new WireFeedOutput();
            output.output(opml, new OutputStreamWriter(os, "UTF-8"));
            os.flush();

        } catch (Exception e) {
            log.error("OPML导出失败: {}", e.getMessage(), e);
            throw new RuntimeException("OPML导出失败: " + e.getMessage());
        }
    }

    private void importOutlines(List<Outline> outlines, Integer folderId, RssOpmlImportModel result) {
        if (outlines == null) return;

        for (Outline outline : outlines) {
            String xmlUrl = outline.getXmlUrl();

            if (xmlUrl != null && !xmlUrl.isEmpty()) {
                // 这是一个RSS源
                result.setTotalCount(result.getTotalCount() + 1);

                Optional<RssSource> existing = rssSourceRepository.findByFeedUrl(xmlUrl);
                if (existing.isPresent()) {
                    result.setDuplicateCount(result.getDuplicateCount() + 1);
                    continue;
                }

                try {
                    RssSource source = new RssSource();
                    source.setName(outline.getText() != null ? outline.getText() : xmlUrl);
                    source.setFeedUrl(xmlUrl);
                    source.setFolderId(folderId);
                    source.setHealthStatus("NORMAL");
                    rssSourceRepository.save(source);
                    result.setCreatedCount(result.getCreatedCount() + 1);
                } catch (Exception e) {
                    log.error("导入源失败: {} - {}", xmlUrl, e.getMessage());
                    result.getFailedUrls().add(xmlUrl);
                }
            } else if (outline.getChildren() != null && !outline.getChildren().isEmpty()) {
                // 这是一个文件夹
                try {
                    RssFolder folder = new RssFolder();
                    folder.setName(outline.getText() != null ? outline.getText() : "未命名文件夹");
                    folder.setParentId(folderId);
                    rssFolderRepository.save(folder);

                    importOutlines(outline.getChildren(), folder.getId(), result);
                } catch (Exception e) {
                    log.error("创建文件夹失败: {}", outline.getText(), e);
                }
            }
        }
    }

    private List<Outline> buildFolderOutlines(Integer folderId, List<RssFolder> allFolders) {
        List<Outline> outlines = new ArrayList<>();

        // 子文件夹
        for (RssFolder folder : allFolders) {
            if (folderId.equals(folder.getParentId())) {
                Outline folderOutline = new Outline();
                folderOutline.setText(folder.getName());
                folderOutline.setTitle(folder.getName());
                folderOutline.setChildren(buildFolderOutlines(folder.getId(), allFolders));
                outlines.add(folderOutline);
            }
        }

        // 该文件夹下的源
        List<RssSource> sources = rssSourceRepository.findByFolderId(folderId);
        for (RssSource source : sources) {
            outlines.add(createSourceOutline(source));
        }

        return outlines;
    }

    private Outline createSourceOutline(RssSource source) {
        Outline outline = new Outline();
        outline.setText(source.getName());
        outline.setTitle(source.getName());
        outline.setType("rss");
        // Outline没有setXmlUrl方法，通过Attribute设置
        List<Attribute> attrs = new ArrayList<>();
        attrs.add(new Attribute("xmlUrl", source.getFeedUrl()));
        outline.setAttributes(attrs);
        return outline;
    }
}

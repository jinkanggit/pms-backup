package com.jinkang.blogservice.service.Impl;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.entity.Bookmark;
import com.jinkang.blogservice.entity.BookmarkSetting;
import com.jinkang.blogservice.entity.BookmarkTag;
import com.jinkang.blogservice.entity.BookmarkVersion;
import com.jinkang.blogservice.model.BookmarkModel;
import com.jinkang.blogservice.model.BookmarkVersionModel;
import com.jinkang.blogservice.query.BookmarkQuery;
import com.jinkang.blogservice.repository.BookmarkRepository;
import com.jinkang.blogservice.repository.BookmarkSettingRepository;
import com.jinkang.blogservice.repository.BookmarkTagRepository;
import com.jinkang.blogservice.repository.BookmarkVersionRepository;
import com.jinkang.blogservice.service.AiAnalysisService;
import com.jinkang.blogservice.service.BookmarkService;
import com.jinkang.blogservice.util.FileValidator;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.persistence.criteria.Predicate;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@Slf4j
public class BookmarkServiceImpl implements BookmarkService {

    @Value("${upload.local.path}")
    private String localPath;

    public static final String BOOKMARKS = "bookmarks/";

    @Resource
    private BookmarkRepository bookmarkRepository;

    @Resource
    private BookmarkVersionRepository bookmarkVersionRepository;

    @Resource
    private BookmarkTagRepository bookmarkTagRepository;

    @Resource
    private BookmarkSettingRepository bookmarkSettingRepository;

    @Resource
    private AiAnalysisService aiAnalysisService;

    @Override
    @Transactional
    public BookmarkVersionModel importBookmarks(MultipartFile file) {
        String versionNo = generateVersionNo();
        String fileName = saveUploadFile(file, versionNo);

        BookmarkVersion version = new BookmarkVersion();
        version.setVersionNo(versionNo);
        version.setFilePath(fileName);
        version.setOriginalFileName(file.getOriginalFilename());
        version.setUploadTime(LocalDateTime.now());
        version.setStatus("processing");
        version.setTotalCount(0);
        version.setParsedCount(0);
        BookmarkVersion savedVersion = bookmarkVersionRepository.save(version);

        try {
            File savedFile = new File(localPath + fileName);
            List<Bookmark> parsedBookmarks = parseNetscapeBookmarkFile(new FileInputStream(savedFile));
            
            Set<String> existingUrls = new HashSet<>();
            List<String> urls = bookmarkRepository.findAllUrls();
            for (String url : urls) {
                existingUrls.add(normalizeUrl(url));
            }
            
            List<Bookmark> newBookmarks = new ArrayList<>();
            int duplicateCount = 0;
            Set<String> currentBatchUrls = new HashSet<>();
            
            for (Bookmark bookmark : parsedBookmarks) {
                String normalizedUrl = normalizeUrl(bookmark.getUrl());
                
                if (existingUrls.contains(normalizedUrl) || currentBatchUrls.contains(normalizedUrl)) {
                    duplicateCount++;
                    continue;
                }
                
                bookmark.setVersionId(savedVersion.getId());
                bookmark.setIsActive(null);
                bookmark.setAiAnalyzed(false);
                newBookmarks.add(bookmark);
                currentBatchUrls.add(normalizedUrl);
            }
            
            bookmarkRepository.saveAll(newBookmarks);

            savedVersion.setTotalCount(parsedBookmarks.size());
            savedVersion.setParsedCount(newBookmarks.size());
            savedVersion.setStatus("completed");
            bookmarkVersionRepository.save(savedVersion);

            if (!newBookmarks.isEmpty()) {
                aiAnalysisService.analyzeBookmarksAsync(newBookmarks);
            }

            log.info("书签导入完成，总计: {}, 新增: {}, 去重: {}", 
                    parsedBookmarks.size(), newBookmarks.size(), duplicateCount);

            return convertToVersionModel(savedVersion);
        } catch (Exception e) {
            log.error("书签导入失败: {}", e.getMessage());
            savedVersion.setStatus("failed");
            bookmarkVersionRepository.save(savedVersion);
            throw new RuntimeException("书签导入失败: " + e.getMessage());
        }
    }

    @Override
    public PageResult<BookmarkModel> getBookmarkPage(BookmarkQuery query, int pageNum, int pageSize) {
        Pageable pageable = PageRequest.of(pageNum - 1, pageSize, Sort.by(Sort.Direction.DESC, "createTime"));

        Specification<Bookmark> spec = (root, criteriaQuery, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (StringUtils.isNotBlank(query.getKeyword())) {
                String keyword = "%" + query.getKeyword().toLowerCase() + "%";
                Predicate titlePredicate = cb.like(cb.lower(root.get("title")), keyword);
                Predicate descPredicate = cb.like(cb.lower(root.get("aiDescription")), keyword);
                Predicate urlPredicate = cb.like(cb.lower(root.get("url")), keyword);
                predicates.add(cb.or(titlePredicate, descPredicate, urlPredicate));
            }

            if (query.getIsActive() != null) {
                predicates.add(cb.equal(root.get("isActive"), query.getIsActive()));
            }

            if (query.getAiAnalyzed() != null) {
                predicates.add(cb.equal(root.get("aiAnalyzed"), query.getAiAnalyzed()));
            }

            if (query.getVersionId() != null) {
                predicates.add(cb.equal(root.get("versionId"), query.getVersionId()));
            }

            if (StringUtils.isNotBlank(query.getFolderPath())) {
                predicates.add(cb.equal(root.get("folderPath"), query.getFolderPath()));
            }

            if (StringUtils.isNotBlank(query.getTag())) {
                List<BookmarkTag> tags = bookmarkTagRepository.findByTagName(query.getTag());
                List<Integer> bookmarkIds = tags.stream().map(BookmarkTag::getBookmarkId).collect(Collectors.toList());
                if (bookmarkIds.isEmpty()) {
                    predicates.add(cb.equal(root.get("id"), -1));
                } else {
                    predicates.add(root.get("id").in(bookmarkIds));
                }
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        org.springframework.data.domain.Page<Bookmark> page = bookmarkRepository.findAll(spec, pageable);

        List<BookmarkModel> models = page.getContent().stream()
                .map(this::convertToModel)
                .collect(Collectors.toList());

        return new PageResult<>(models, pageable, page.getTotalElements());
    }

    @Override
    public BookmarkModel getBookmarkById(Integer id) {
        return bookmarkRepository.findById(id)
                .map(this::convertToModel)
                .orElse(null);
    }

    @Override
    @Transactional
    public BookmarkModel updateBookmark(BookmarkQuery query) {
        Bookmark bookmark = bookmarkRepository.findById(query.getId())
                .orElseThrow(() -> new RuntimeException("书签不存在"));

        if (StringUtils.isNotBlank(query.getTitle())) {
            bookmark.setTitle(query.getTitle());
        }
        if (StringUtils.isNotBlank(query.getUrl())) {
            bookmark.setUrl(query.getUrl());
        }
        if (StringUtils.isNotBlank(query.getAiDescription())) {
            bookmark.setAiDescription(query.getAiDescription());
        }

        Bookmark saved = bookmarkRepository.save(bookmark);

        if (query.getTags() != null && !query.getTags().isEmpty()) {
            bookmarkTagRepository.deleteByBookmarkId(saved.getId());
            List<BookmarkTag> tags = query.getTags().stream().map(tagName -> {
                BookmarkTag tag = new BookmarkTag();
                tag.setBookmarkId(saved.getId());
                tag.setTagName(tagName);
                return tag;
            }).collect(Collectors.toList());
            bookmarkTagRepository.saveAll(tags);
        }

        return convertToModel(saved);
    }

    @Override
    @Transactional
    public BookmarkModel createBookmark(BookmarkQuery query) {
        if (StringUtils.isBlank(query.getUrl())) {
            throw new RuntimeException("URL不能为空");
        }

        String normalizedUrl = normalizeUrl(query.getUrl());
        List<String> existingUrls = bookmarkRepository.findAllUrls();
        for (String url : existingUrls) {
            if (normalizeUrl(url).equals(normalizedUrl)) {
                throw new RuntimeException("该URL已存在");
            }
        }

        Bookmark bookmark = new Bookmark();
        bookmark.setUrl(query.getUrl());
        bookmark.setTitle(StringUtils.isNotBlank(query.getTitle()) ? query.getTitle() : query.getUrl());
        bookmark.setAiDescription(query.getAiDescription());
        bookmark.setFolderPath(query.getFolderPath());
        bookmark.setAddTime(LocalDateTime.now());
        bookmark.setIsActive(null);
        bookmark.setAiAnalyzed(false);

        Bookmark saved = bookmarkRepository.save(bookmark);

        if (query.getTags() != null && !query.getTags().isEmpty()) {
            List<BookmarkTag> tags = query.getTags().stream().map(tagName -> {
                BookmarkTag tag = new BookmarkTag();
                tag.setBookmarkId(saved.getId());
                tag.setTagName(tagName);
                return tag;
            }).collect(Collectors.toList());
            bookmarkTagRepository.saveAll(tags);
        }

        aiAnalysisService.analyzeSingleBookmark(saved);

        return convertToModel(saved);
    }

    @Override
    @Transactional
    public void deleteBookmark(Integer id) {
        bookmarkTagRepository.deleteByBookmarkId(id);
        bookmarkRepository.deleteById(id);
    }

    @Override
    public void checkBookmarkAvailability(Integer id) {
        Bookmark bookmark = bookmarkRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("书签不存在"));

        try {
            URL url = new URL(bookmark.getUrl());
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("HEAD");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);
            connection.setInstanceFollowRedirects(true);

            int responseCode = connection.getResponseCode();
            bookmark.setHttpStatus(responseCode);
            bookmark.setIsActive(responseCode >= 200 && responseCode < 400);
            bookmark.setLastCheckedAt(LocalDateTime.now());
            bookmark.setCheckError(null);

            connection.disconnect();
        } catch (Exception e) {
            bookmark.setIsActive(false);
            bookmark.setLastCheckedAt(LocalDateTime.now());
            bookmark.setCheckError(e.getMessage());
        }

        bookmarkRepository.save(bookmark);
    }

    @Override
    public List<String> getAllTags() {
        return bookmarkTagRepository.findDistinctTagNames().stream()
                .sorted()
                .collect(Collectors.toList());
    }

    @Override
    public List<String> getAllFolderPaths() {
        return bookmarkRepository.findAllFolderPaths().stream()
                .filter(StringUtils::isNotBlank)
                .sorted()
                .collect(Collectors.toList());
    }

    @Override
    public BookmarkVersionModel getVersionById(Integer versionId) {
        return bookmarkVersionRepository.findById(versionId)
                .map(this::convertToVersionModel)
                .orElse(null);
    }

    @Override
    public PageResult<BookmarkVersionModel> getVersionPage(int pageNum, int pageSize) {
        Pageable pageable = PageRequest.of(pageNum - 1, pageSize, Sort.by(Sort.Direction.DESC, "uploadTime"));
        org.springframework.data.domain.Page<BookmarkVersion> page = bookmarkVersionRepository.findAll(pageable);

        List<BookmarkVersionModel> models = page.getContent().stream()
                .map(this::convertToVersionModel)
                .collect(Collectors.toList());

        return new PageResult<>(models, pageable, page.getTotalElements());
    }

    @Override
    public void exportBookmarks(BookmarkQuery query, HttpServletResponse response) {
        List<Bookmark> bookmarks;
        if (query == null) {
            bookmarks = bookmarkRepository.findAll(Sort.by(Sort.Direction.ASC, "folderPath", "createTime"));
        } else {
            Specification<Bookmark> spec = buildSpecification(query);
            bookmarks = bookmarkRepository.findAll(spec, Sort.by(Sort.Direction.ASC, "folderPath", "createTime"));
        }

        try {
            response.setContentType("text/html;charset=UTF-8");
            response.setHeader("Content-Disposition", "attachment;filename=" + 
                    URLEncoder.encode("bookmarks_export_" + 
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".html", "UTF-8"));

            PrintWriter writer = response.getWriter();
            writer.println("<!DOCTYPE NETSCAPE-Bookmark-file-1>");
            writer.println("<!-- This is an automatically generated file. -->");
            writer.println("<!-- It will be read by browsers bookmark import feature. -->");
            writer.println("<META HTTP-EQUIV=\"Content-Type\" CONTENT=\"text/html; charset=UTF-8\">");
            writer.println("<TITLE>Bookmarks</TITLE>");
            writer.println("<H1>Bookmarks</H1>");
            writer.println("<DL><p>");

            String currentFolder = "";
            for (Bookmark bookmark : bookmarks) {
                String folderPath = bookmark.getFolderPath() != null ? bookmark.getFolderPath() : "";
                
                if (!folderPath.equals(currentFolder)) {
                    currentFolder = writeFolderHierarchy(writer, currentFolder, folderPath);
                }

                long addDate = 0;
                if (bookmark.getAddTime() != null) {
                    addDate = bookmark.getAddTime().toEpochSecond(java.time.ZoneOffset.ofHours(8));
                } else if (bookmark.getCreateTime() != null) {
                    addDate = bookmark.getCreateTime().toEpochSecond(java.time.ZoneOffset.ofHours(8));
                }

                String title = bookmark.getTitle() != null ? bookmark.getTitle() : bookmark.getUrl();
                writer.println("    <DT><A HREF=\"" + escapeHtml(bookmark.getUrl()) + 
                        "\" ADD_DATE=\"" + addDate + "\">" + escapeHtml(title) + "</A>");
            }

            while (currentFolder.contains("/")) {
                writer.println("</DL><p>");
                int lastSlash = currentFolder.lastIndexOf("/");
                currentFolder = currentFolder.substring(0, lastSlash);
            }
            if (!currentFolder.isEmpty()) {
                writer.println("</DL><p>");
            }

            writer.println("</DL><p>");
            writer.flush();

            log.info("书签导出完成，共导出 {} 个书签", bookmarks.size());
        } catch (IOException e) {
            log.error("书签导出失败: {}", e.getMessage());
            throw new RuntimeException("书签导出失败: " + e.getMessage());
        }
    }

    private String writeFolderHierarchy(PrintWriter writer, String currentFolder, String targetFolder) {
        String[] currentParts = currentFolder.isEmpty() ? new String[0] : currentFolder.split("/");
        String[] targetParts = targetFolder.isEmpty() ? new String[0] : targetFolder.split("/");

        int commonLength = 0;
        int minLen = Math.min(currentParts.length, targetParts.length);
        for (int i = 0; i < minLen; i++) {
            if (currentParts[i].equals(targetParts[i])) {
                commonLength++;
            } else {
                break;
            }
        }

        for (int i = currentParts.length - 1; i >= commonLength; i--) {
            writer.println("</DL><p>");
        }

        for (int i = commonLength; i < targetParts.length; i++) {
            writer.println("    <DT><H3>" + escapeHtml(targetParts[i]) + "</H3>");
            writer.println("    <DL><p>");
        }

        return targetFolder;
    }

    private String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;")
                   .replace("'", "&#39;");
    }

    private Specification<Bookmark> buildSpecification(BookmarkQuery query) {
        return (root, criteriaQuery, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (StringUtils.isNotBlank(query.getKeyword())) {
                String keyword = "%" + query.getKeyword().toLowerCase() + "%";
                Predicate titlePredicate = cb.like(cb.lower(root.get("title")), keyword);
                Predicate descPredicate = cb.like(cb.lower(root.get("aiDescription")), keyword);
                Predicate urlPredicate = cb.like(cb.lower(root.get("url")), keyword);
                predicates.add(cb.or(titlePredicate, descPredicate, urlPredicate));
            }

            if (query.getIsActive() != null) {
                predicates.add(cb.equal(root.get("isActive"), query.getIsActive()));
            }

            if (query.getAiAnalyzed() != null) {
                predicates.add(cb.equal(root.get("aiAnalyzed"), query.getAiAnalyzed()));
            }

            if (query.getVersionId() != null) {
                predicates.add(cb.equal(root.get("versionId"), query.getVersionId()));
            }

            if (StringUtils.isNotBlank(query.getFolderPath())) {
                predicates.add(cb.equal(root.get("folderPath"), query.getFolderPath()));
            }

            if (StringUtils.isNotBlank(query.getTag())) {
                List<BookmarkTag> tags = bookmarkTagRepository.findByTagName(query.getTag());
                List<Integer> bookmarkIds = tags.stream().map(BookmarkTag::getBookmarkId).collect(Collectors.toList());
                if (bookmarkIds.isEmpty()) {
                    predicates.add(cb.equal(root.get("id"), -1));
                } else {
                    predicates.add(root.get("id").in(bookmarkIds));
                }
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private String generateVersionNo() {
        return "V" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
    }

    private String normalizeUrl(String url) {
        if (url == null) return "";
        String normalized = url.trim().toLowerCase();
        if (normalized.startsWith("http://")) {
            normalized = normalized.substring(7);
        } else if (normalized.startsWith("https://")) {
            normalized = normalized.substring(8);
        }
        if (normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        return normalized;
    }

    private String saveUploadFile(MultipartFile file, String versionNo) {
        FileValidator.validateDocumentFile(file);
        try {
            String extName = ".html";
            String fileName = versionNo + extName;
            File directory = new File(localPath + BOOKMARKS);
            if (!directory.exists()) {
                directory.mkdirs();
            }
            File dest = new File(directory.getAbsolutePath(), fileName);
            file.transferTo(dest.getAbsoluteFile());
            return BOOKMARKS + fileName;
        } catch (Exception e) {
            throw new RuntimeException("文件保存失败: " + e.getMessage());
        }
    }

    private List<Bookmark> parseNetscapeBookmarkFile(InputStream inputStream) {
        List<Bookmark> bookmarks = new ArrayList<>();
        try {
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
            String line;
            String currentFolder = "";
            Pattern dtPattern = Pattern.compile("ADD_DATE=\"(\\d+)\"");
            Pattern hrefPattern = Pattern.compile("HREF=\"([^\"]+)\"");
            Pattern titlePattern = Pattern.compile(">([^<]+)</A>", Pattern.CASE_INSENSITIVE);
            Pattern folderPattern = Pattern.compile("<DT><H3[^>]*>([^<]+)</H3>", Pattern.CASE_INSENSITIVE);
            Pattern dlEndPattern = Pattern.compile("</DL>");

            while ((line = reader.readLine()) != null) {
                line = line.trim();

                if (folderPattern.matcher(line).find()) {
                    Matcher matcher = folderPattern.matcher(line);
                    if (matcher.find()) {
                        String folderName = matcher.group(1).trim();
                        if (StringUtils.isNotBlank(currentFolder)) {
                            currentFolder = currentFolder + "/" + folderName;
                        } else {
                            currentFolder = folderName;
                        }
                    }
                    continue;
                }

                if (dlEndPattern.matcher(line).find()) {
                    int lastSlash = currentFolder.lastIndexOf("/");
                    if (lastSlash >= 0) {
                        currentFolder = currentFolder.substring(0, lastSlash);
                    } else {
                        currentFolder = "";
                    }
                    continue;
                }

                if (line.toUpperCase().contains("<A ") && line.toUpperCase().contains("</A>")) {
                    Bookmark bookmark = new Bookmark();
                    bookmark.setFolderPath(currentFolder);

                    Matcher hrefMatcher = hrefPattern.matcher(line);
                    if (hrefMatcher.find()) {
                        bookmark.setUrl(hrefMatcher.group(1));
                    }

                    Matcher titleMatcher = titlePattern.matcher(line);
                    if (titleMatcher.find()) {
                        bookmark.setTitle(titleMatcher.group(1).trim());
                    }

                    Matcher dtMatcher = dtPattern.matcher(line);
                    if (dtMatcher.find()) {
                        long addDate = Long.parseLong(dtMatcher.group(1));
                        bookmark.setAddTime(LocalDateTime.ofEpochSecond(addDate, 0, java.time.ZoneOffset.ofHours(8)));
                    }

                    if (StringUtils.isNotBlank(bookmark.getUrl())) {
                        bookmarks.add(bookmark);
                    }
                }
            }
        } catch (Exception e) {
            log.error("解析书签文件失败: {}", e.getMessage());
            throw new RuntimeException("解析书签文件失败: " + e.getMessage());
        }
        return bookmarks;
    }

    private BookmarkModel convertToModel(Bookmark bookmark) {
        BookmarkModel model = new BookmarkModel();
        BeanUtils.copyProperties(bookmark, model);
        List<BookmarkTag> tags = bookmarkTagRepository.findByBookmarkId(bookmark.getId());
        model.setTags(tags.stream().map(BookmarkTag::getTagName).collect(Collectors.toList()));

        if (bookmark.getVersionId() != null) {
            bookmarkVersionRepository.findById(bookmark.getVersionId())
                    .ifPresent(v -> model.setVersionNo(v.getVersionNo()));
        }
        return model;
    }

    private BookmarkVersionModel convertToVersionModel(BookmarkVersion version) {
        BookmarkVersionModel model = new BookmarkVersionModel();
        BeanUtils.copyProperties(version, model);
        return model;
    }
}

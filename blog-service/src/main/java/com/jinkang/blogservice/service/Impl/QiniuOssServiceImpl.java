package com.jinkang.blogservice.service.Impl;

import com.jinkang.blogservice.service.QiniuOssService;
import com.jinkang.blogservice.service.SystemConfigService;
import com.jinkang.blogservice.util.FileUtils;
import com.qiniu.http.Response;
import com.qiniu.storage.BucketManager;
import com.qiniu.storage.Configuration;
import com.qiniu.storage.Region;
import com.qiniu.storage.UploadManager;
import com.qiniu.storage.model.FileInfo;
import com.qiniu.storage.model.FileListing;
import com.qiniu.util.Auth;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;

@Service
@Slf4j
public class QiniuOssServiceImpl implements QiniuOssService {

    @Resource
    private SystemConfigService systemConfigService;

    @Override
    public boolean isEnabled() {
        String enabled = systemConfigService.getConfigValue("oss.qiniu.enabled");
        return "true".equalsIgnoreCase(enabled) && getAccessKey() != null && !getAccessKey().isEmpty()
                && getSecretKey() != null && !getSecretKey().isEmpty()
                && getBucket() != null && !getBucket().isEmpty()
                && getDomain() != null && !getDomain().isEmpty();
    }

    private String getAccessKey() {
        return systemConfigService.getConfigValue("oss.qiniu.accessKey");
    }

    private String getSecretKey() {
        return systemConfigService.getConfigValue("oss.qiniu.secretKey");
    }

    private String getBucket() {
        return systemConfigService.getConfigValue("oss.qiniu.bucket");
    }

    @Override
    public String getDomain() {
        String domain = systemConfigService.getConfigValue("oss.qiniu.domain");
        if (domain != null && !domain.isEmpty() && !domain.endsWith("/")) {
            domain = domain + "/";
        }
        return domain;
    }

    private long getTotalSpaceMBConfig() {
        String val = systemConfigService.getConfigValue("oss.qiniu.totalSpaceMB");
        if (val != null && !val.isEmpty()) {
            try {
                return Long.parseLong(val);
            } catch (NumberFormatException e) {
                // ignore
            }
        }
        return 1024;
    }

    private Auth getAuth() {
        return Auth.create(getAccessKey(), getSecretKey());
    }

    private UploadManager getUploadManager() {
        Configuration cfg = new Configuration(Region.autoRegion());
        return new UploadManager(cfg);
    }

    private BucketManager getBucketManager() {
        Configuration cfg = new Configuration(Region.autoRegion());
        return new BucketManager(getAuth(), cfg);
    }

    @Override
    public String upload(MultipartFile file, String category) {
        try {
            String md5 = FileUtils.getMd5(file.getInputStream());
            String extName = FileUtils.getExtName(file.getOriginalFilename());
            String fileName = md5 + extName;
            String key = category + fileName;

            String upToken = getAuth().uploadToken(getBucket(), key);
            Response response = getUploadManager().put(file.getBytes(), key, upToken);

            if (response.isOK()) {
                return getDownloadUrl(key);
            } else {
                log.error("七牛云上传失败: {}", response.toString());
                throw new RuntimeException("上传失败: " + response.error);
            }
        } catch (Exception e) {
            log.error("七牛云上传异常: {}", e.getMessage());
            throw new RuntimeException("上传失败: " + e.getMessage());
        }
    }

    @Override
    public String upload(byte[] data, String fileName, String category) {
        try {
            String key = category + fileName;
            String upToken = getAuth().uploadToken(getBucket(), key);
            Response response = getUploadManager().put(data, key, upToken);

            if (response.isOK()) {
                return getDownloadUrl(key);
            } else {
                log.error("七牛云上传失败: {}", response.toString());
                throw new RuntimeException("上传失败: " + response.error);
            }
        } catch (Exception e) {
            log.error("七牛云上传异常: {}", e.getMessage());
            throw new RuntimeException("上传失败: " + e.getMessage());
        }
    }

    /**
     * 生成下载URL
     * 公开空间直接返回原始URL，私有空间返回带签名的URL（有效期7天）
     */
    private String getDownloadUrl(String key) {
        String domain = systemConfigService.getConfigValue("oss.qiniu.domain");
        if (domain != null && !domain.isEmpty() && !domain.endsWith("/")) {
            domain = domain + "/";
        }
        String publicUrl = domain + key;
        // 判断是否为私有空间，如果是则生成带签名的下载URL
        String isPrivate = systemConfigService.getConfigValue("oss.qiniu.private");
        if ("true".equalsIgnoreCase(isPrivate)) {
            // 私有空间：生成带签名URL，有效期7天（604800秒）
            return getAuth().privateDownloadUrl(publicUrl, 604800);
        }
        // 公开空间：直接返回原始URL
        return publicUrl;
    }

    @Override
    public void delete(String fileUrl) {
        try {
            String domain = getDomain();
            String key = fileUrl;
            if (fileUrl != null && domain != null && fileUrl.startsWith(domain)) {
                key = fileUrl.substring(domain.length());
            }
            BucketManager bucketManager = getBucketManager();
            bucketManager.delete(getBucket(), key);
            log.info("七牛云文件删除成功: {}", key);
        } catch (Exception e) {
            log.error("七牛云文件删除失败: {}", e.getMessage());
        }
    }

    @Override
    public long getUsedSpaceMB() {
        try {
            if (!isEnabled()) {
                return 0;
            }
            return estimateUsedSpaceMB();
        } catch (Exception e) {
            log.error("获取七牛云使用量失败: {}", e.getMessage());
            return 0;
        }
    }

    private long estimateUsedSpaceMB() {
        try {
            BucketManager bucketManager = getBucketManager();
            FileListing fileListing = bucketManager.listFilesV2(getBucket(), "", "", 1000, "");
            long totalBytes = 0;
            if (fileListing.items != null) {
                for (FileInfo fi : fileListing.items) {
                    totalBytes += fi.fsize;
                }
            }
            if (!fileListing.isEOF()) {
                long avgSize = totalBytes / 1000;
                totalBytes = avgSize * 1500;
            }
            return totalBytes / (1024 * 1024);
        } catch (Exception e) {
            log.error("估算七牛云使用量失败: {}", e.getMessage());
            return 0;
        }
    }

    @Override
    public long getTotalSpaceMB() {
        return getTotalSpaceMBConfig();
    }

    @Override
    public String signUrl(String url) {
        if (url == null || url.isEmpty() || !isEnabled()) {
            return url;
        }
        String domain = getDomain();
        if (!url.startsWith(domain)) {
            return url;
        }
        String isPrivate = systemConfigService.getConfigValue("oss.qiniu.private");
        if (!"true".equalsIgnoreCase(isPrivate)) {
            return url;
        }
        // 私有空间：给URL补签名，有效期7天
        return getAuth().privateDownloadUrl(url, 604800);
    }

    @Override
    public void deleteByPrefix(String prefix) {
        if (!isEnabled()) {
            return;
        }
        try {
            BucketManager bucketManager = getBucketManager();
            // 列出前缀下的所有文件并逐个删除
            FileListing fileListing = bucketManager.listFilesV2(getBucket(), prefix, "", 1000, "");
            if (fileListing.items != null) {
                for (FileInfo fi : fileListing.items) {
                    try {
                        bucketManager.delete(getBucket(), fi.key);
                        log.info("删除OSS文件: {}", fi.key);
                    } catch (Exception e) {
                        log.warn("删除OSS文件失败: {}, 原因: {}", fi.key, e.getMessage());
                    }
                }
            }
        } catch (Exception e) {
            log.error("按前缀删除OSS文件失败: {}", e.getMessage());
        }
    }

    @Override
    public void move(String oldKey, String newKey) {
        if (!isEnabled()) {
            return;
        }
        try {
            BucketManager bucketManager = getBucketManager();
            bucketManager.move(getBucket(), oldKey, getBucket(), newKey);
            log.info("OSS文件移动: {} -> {}", oldKey, newKey);
        } catch (Exception e) {
            log.error("OSS文件移动失败: {} -> {}, 原因: {}", oldKey, newKey, e.getMessage());
        }
    }
}

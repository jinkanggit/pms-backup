package com.jinkang.blogservice.service;

import org.springframework.web.multipart.MultipartFile;

public interface QiniuOssService {
    boolean isEnabled();
    String upload(MultipartFile file, String category);
    String upload(byte[] data, String fileName, String category);
    void delete(String fileUrl);
    long getUsedSpaceMB();
    long getTotalSpaceMB();
    String getDomain();
    /**
     * 如果是私有空间，给URL补签名；公开空间直接返回原URL
     */
    String signUrl(String url);

    /**
     * 按前缀删除文件（用于删除文章目录下所有文件）
     */
    void deleteByPrefix(String prefix);

    /**
     * 移动文件（用于draft图片迁移到文章目录）
     */
    void move(String oldKey, String newKey);
}

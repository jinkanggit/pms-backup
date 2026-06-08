package com.jinkang.blogservice.controller;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.entity.Photo;
import com.jinkang.blogservice.entity.User;
import com.jinkang.blogservice.service.ArticleService;
import com.jinkang.blogservice.service.PhotoService;
import com.jinkang.blogservice.service.QiniuOssService;
import com.jinkang.blogservice.service.UserService;
import com.jinkang.blogservice.util.JsonResult;
import com.jinkang.blogservice.util.ThumbnailUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.shiro.SecurityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

@Api(tags = "照片管理")
@RestController
@RequestMapping("/photo")
public class PhotoController {

    private static final Logger log = LoggerFactory.getLogger(PhotoController.class);

    @Resource
    private PhotoService photoService;

    @Resource
    private ArticleService articleService;

    @Resource
    private UserService userService;

    @Resource
    private QiniuOssService qiniuOssService;

    @ApiOperation(value = "上传照片")
    @PostMapping("/upload")
    public JsonResult<Object> upload(@RequestParam("file") MultipartFile file,
                                     @RequestParam("albumId") Integer albumId,
                                     @RequestParam(value = "description", required = false) String description) {
        // 上传到 albums/{albumId}/ 目录（七牛云OSS或本地）
        String category = "albums/" + albumId + "/";
        String url = articleService.uploadFileToCategory(file, category);
        if (url == null) {
            return JsonResult.error("文件上传失败");
        }

        // 从Shiro获取当前用户ID
        Integer uploaderId = 1;
        try {
            String username = (String) SecurityUtils.getSubject().getPrincipal();
            if (username != null) {
                User user = userService.getUserByUserName(username);
                if (user != null) {
                    uploaderId = user.getId();
                }
            }
        } catch (Exception e) {
            log.warn("获取当前用户ID失败，使用默认值: {}", e.getMessage());
        }

        // 生成缩略图路径
        String thumbnailPath = generateThumbnailPath(url);

        // 保存照片元数据
        Photo photo = new Photo();
        photo.setPhotoName(file.getOriginalFilename());
        photo.setPhotoMd5Name(url.hashCode() + "");
        photo.setDescription(description);
        photo.setAlbumId(albumId);
        photo.setUploaderId(uploaderId);
        photo.setOriginalPhotoPath(url);
        photo.setThumbnailPath(thumbnailPath);
        photo.setFileType(file.getContentType());
        photo.setFileSize((int) file.getSize());

        // 读取图片尺寸
        try {
            int[] dimensions = ThumbnailUtil.getImageDimensions(file.getInputStream());
            if (dimensions != null) {
                photo.setWidth(dimensions[0]);
                photo.setHeight(dimensions[1]);
            }
        } catch (Exception e) {
            log.warn("读取图片尺寸失败: {}", e.getMessage());
        }

        Photo result = photoService.saveOrUpdate(photo);
        if (result == null) {
            return JsonResult.error("保存照片信息失败");
        }
        return JsonResult.success(result);
    }

    /**
     * 生成缩略图路径
     * 七牛云OSS: 利用图片处理参数 ?imageView2/2/w/300
     * 本地存储: 使用 /albums/thumbnail/ 路径前缀
     */
    private String generateThumbnailPath(String originalUrl) {
        boolean ossEnabled = qiniuOssService != null && qiniuOssService.isEnabled();
        log.info("生成缩略图路径: ossEnabled={}, originalUrl={}", ossEnabled, originalUrl);
        if (ossEnabled) {
            // 七牛云图片处理：追加缩略图参数，宽度300，等比缩放
            String separator = originalUrl.contains("?") ? "&" : "?";
            String thumbnailUrl = originalUrl + separator + "imageView2/2/w/300";
            log.info("七牛云缩略图URL: {}", thumbnailUrl);
            return thumbnailUrl;
        }
        // 本地存储：暂用原图，后续可扩展生成缩略图文件
        return originalUrl;
    }

    @ApiOperation(value = "获取照片详情")
    @PostMapping("/getPhotoById")
    public JsonResult<Object> getPhotoById(@RequestBody Photo photo) {
        if (photo.getId() == null) {
            return JsonResult.error("照片ID不能为空");
        }
        Photo result = photoService.findById(photo.getId());
        if (result == null) {
            return JsonResult.error("照片不存在");
        }
        return JsonResult.success(result);
    }

    @ApiOperation(value = "照片列表")
    @PostMapping("/list")
    public JsonResult<Object> listPage(@RequestBody Map<String, Object> params) {
        Integer albumId = params.get("albumId") != null ? Integer.valueOf(params.get("albumId").toString()) : null;
        int page = params.get("page") != null ? Integer.valueOf(params.get("page").toString()) : 1;
        int size = params.get("size") != null ? Integer.valueOf(params.get("size").toString()) : 10;
        // 前端传入的page是1-indexed，转换为0-indexed
        PageRequest pageRequest = PageRequest.of(Math.max(page - 1, 0), size);
        PageResult<Photo> photoList = photoService.getPhotoPage(pageRequest, albumId);
        return JsonResult.success(photoList);
    }

    @ApiOperation(value = "系统参数")
    @PostMapping("/systemParam")
    public JsonResult<Object> systemParam() {
        Map<String, Object> params = new HashMap<>();
        params.put("maxFileSize", 10 * 1024 * 1024);
        params.put("allowedTypes", new String[]{"jpg", "jpeg", "png", "gif", "webp"});
        return JsonResult.success(params);
    }

    @ApiOperation(value = "新增或修改照片")
    @PostMapping("/saveOrUpdate")
    public JsonResult<Object> saveOrUpdate(@RequestBody Photo photo) {
        Photo result = photoService.saveOrUpdate(photo);
        if (result == null) {
            return JsonResult.error("操作失败");
        }
        return JsonResult.success(result);
    }

    @ApiOperation(value = "删除照片")
    @PostMapping("/deleteById")
    public JsonResult<Object> deleteById(@RequestBody Photo photo) {
        if (photo.getId() == null) {
            return JsonResult.error("照片ID不能为空");
        }
        photoService.deleteById(photo.getId());
        return JsonResult.success();
    }
}

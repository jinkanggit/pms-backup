package com.jinkang.blogservice.controller;

import com.jinkang.blogservice.config.page.PageBase;
import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.entity.Album;
import com.jinkang.blogservice.entity.User;
import com.jinkang.blogservice.query.PageRequestApi;
import com.jinkang.blogservice.service.AlbumService;
import com.jinkang.blogservice.service.QiniuOssService;
import com.jinkang.blogservice.service.UserService;
import com.jinkang.blogservice.util.JsonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.shiro.SecurityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

@Api(tags = "相册管理")
@RestController
@RequestMapping("/album")
public class AlbumController {

    private static final Logger log = LoggerFactory.getLogger(AlbumController.class);

    @Resource
    private AlbumService albumService;

    @Resource
    private UserService userService;

    @Resource
    private QiniuOssService qiniuOssService;

    @ApiOperation(value = "相册列表")
    @PostMapping("/list")
    public JsonResult<Object> listPage(@RequestBody @Valid PageRequestApi<PageBase> pageRequest) {
        PageResult<Album> albumList = albumService.getAlbumPage(pageRequest.getBody().getPageRequest());
        // 为封面图追加七牛云缩略图参数
        if (albumList != null && albumList.getResult() != null) {
            for (Album album : albumList.getResult()) {
                album.setAlbumPhotoPath(appendThumbnailParam(album.getAlbumPhotoPath()));
            }
        }
        return JsonResult.success(albumList);
    }

    /**
     * 为七牛云图片URL追加缩略图参数
     */
    private String appendThumbnailParam(String url) {
        if (url == null || url.isEmpty()) return url;
        if (qiniuOssService != null && qiniuOssService.isEnabled()) {
            if (!url.contains("imageView2")) {
                String separator = url.contains("?") ? "&" : "?";
                return url + separator + "imageView2/2/w/400";
            }
        }
        return url;
    }

    @ApiOperation(value = "新增或修改相册")
    @PostMapping("/saveOrUpdate")
    public JsonResult<Object> saveOrUpdate(@RequestBody @Valid Album album) {
        // 新建时设置creatorId
        if (album.getId() == null && album.getCreatorId() == null) {
            try {
                String username = (String) SecurityUtils.getSubject().getPrincipal();
                if (username != null) {
                    User user = userService.getUserByUserName(username);
                    if (user != null) {
                        album.setCreatorId(user.getId());
                    }
                }
            } catch (Exception e) {
                log.warn("获取当前用户ID失败: {}", e.getMessage());
            }
        }
        // 编辑时保留原有的creatorId
        if (album.getId() != null && album.getCreatorId() == null) {
            Album existing = albumService.findById(album.getId());
            if (existing != null && existing.getCreatorId() != null) {
                album.setCreatorId(existing.getCreatorId());
            }
        }
        Album result = albumService.saveOrUpdate(album);
        if (result == null) {
            return JsonResult.error("操作失败");
        }
        return JsonResult.success(result);
    }

    @ApiOperation(value = "设置相册封面")
    @PostMapping("/setCoverImgAddr")
    public JsonResult<Object> setCoverImgAddr(@RequestBody @Valid Album album) {
        Album existingAlbum = albumService.findById(album.getId());
        if (existingAlbum == null) {
            return JsonResult.error("相册不存在");
        }
        existingAlbum.setAlbumPhotoPath(album.getAlbumPhotoPath());
        Album result = albumService.saveOrUpdate(existingAlbum);
        return JsonResult.success(result);
    }

    @ApiOperation(value = "删除相册")
    @PostMapping("/deleteById")
    public JsonResult<Object> deleteById(@RequestBody Album album) {
        if (album.getId() == null) {
            return JsonResult.error("相册ID不能为空");
        }
        albumService.deleteById(album.getId());
        return JsonResult.success();
    }
}

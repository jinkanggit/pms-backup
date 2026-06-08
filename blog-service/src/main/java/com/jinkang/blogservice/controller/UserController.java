package com.jinkang.blogservice.controller;

import cn.hutool.core.util.StrUtil;
import com.jinkang.blogservice.entity.User;
import com.jinkang.blogservice.enumerate.ErrorCodeEnum;
import com.jinkang.blogservice.config.page.PageBase;
import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.model.LoginModel;
import com.jinkang.blogservice.model.UserModel;
import com.jinkang.blogservice.query.PageRequestApi;
import com.jinkang.blogservice.service.QiniuOssService;
import com.jinkang.blogservice.service.UserService;
import com.jinkang.blogservice.util.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.map.HashedMap;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.authc.AuthenticationException;
import org.apache.shiro.authc.IncorrectCredentialsException;
import org.apache.shiro.authc.LockedAccountException;
import org.apache.shiro.authc.UsernamePasswordToken;
import org.apache.shiro.subject.Subject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import javax.annotation.Resource;
import javax.validation.Valid;
import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Api(tags = "用户管理")
@RestController
@Slf4j
@RequestMapping("/user")
public class UserController {

    @Resource
    UserService userService;

    @Resource
    QiniuOssService qiniuOssService;

    @Value("${upload.local.path:/tmp/personal-blog/uploadFile/}")
    private String uploadLocalPath;

    @ApiOperation(value = "用户登陆")
    @PostMapping("/login")
    public JsonResult<Object> login(@RequestBody LoginModel loginModel) {
        log.info("{} 在请求登陆！", loginModel.getUserName());
        Subject subject = SecurityUtils.getSubject();
        UsernamePasswordToken token = new UsernamePasswordToken(loginModel.getUserName(), loginModel.getPassWord());

        try {
            subject.login(token);
            Map<String, Object> ret = new HashedMap();
            ret.put("token", subject.getSession().getId());
            log.info("{} login success", loginModel.getUserName());
            return JsonResult.success(ret);
        } catch (IncorrectCredentialsException e) {
            log.info("login fail {}", e.getMessage());
            return JsonResult.success(ErrorCodeEnum.NOT_LOGIN);
        } catch (LockedAccountException e) {
            log.info("login fail {}", e.getMessage());
            return JsonResult.success(ErrorCodeEnum.ERROR_CODE);
        } catch (AuthenticationException e) {
            log.info("login fail {}", e.getMessage());
            return JsonResult.success(ErrorCodeEnum.USER_NOT_EXIST);
        } catch (Exception e) {
            e.printStackTrace();
            log.info("login fail {}", e.getMessage());
            return JsonResult.error(ErrorCodeEnum.ERROR_CODE);
        }
    }

    @ApiOperation(value = "用户登陆信息")
    @GetMapping("/info")
    public JsonResult<Object> info() {
        String username = (String) SecurityUtils.getSubject().getPrincipal();
        User user = userService.getUserByUserName(username);
        Map<String, Object> ret = new HashMap<>(5);
        ret.put("roles", "[admin]");
        ret.put("name", user.getUserName());
        ret.put("nickName", user.getNickname());
        ret.put("avatar", qiniuOssService.signUrl(user.getAvatar() != null ? user.getAvatar() : "https://wpimg.wallstcn.com/f778738c-e4f8-4870-b634-56703b4acafe.gif"));
        ret.put("email", user.getEmail());
        ret.put("userId", user.getId());
        return JsonResult.success(ret);
    }

    @RequestMapping("/logout")
    public JsonResult<Object> logout() {
        Subject subject = SecurityUtils.getSubject();
        subject.logout();
        return JsonResult.success("成功登出");
    }

    @RequestMapping("/unauth")
    public JsonResult<Object> unauth() {
        return JsonResult.error(ErrorCodeEnum.NOT_LOGIN);
    }

    @ApiOperation(value = "用户列表")
    @PostMapping("/list")
    public JsonResult<Object> list(@RequestBody @Valid PageRequestApi<PageBase> pageRequest) {
        PageResult<User> userPage = userService.getUserPage(pageRequest.getBody().getPageRequest());
        // 清除密码字段
        userPage.getResult().forEach(u -> u.setPassWord(null));
        return JsonResult.success(userPage);
    }

    /**
     * 添加用户
     *
     * @return
     */
    @ApiOperation(value = "用户创建")
    @PostMapping("/create")
    public JsonResult<Object> userCreate(@RequestBody @Valid UserModel user) {
        if (StrUtil.isEmpty(user.getPassWord())) {
            return JsonResult.error("密码为空，请填写密码！");
        }

        if (StrUtil.isEmpty(user.getUserName())) {
            return JsonResult.error("用户名为空，请填写用户名！");
        }

        User existingUser = userService.getUserByUserName(user.getUserName());
        if (existingUser != null) {
            return JsonResult.error("用户名已存在，请更换用户名！");
        }

        if (!PhoneUtil.checkMobile(user.getPhone())) {
            return JsonResult.error("手机号码格式有误！");
        }

        user.setPassWord(PasswordUtil.encrypt(user.getPassWord()));
        userService.createUser(user);
        return JsonResult.success();
    }

    /**
     * 修改用户
     * return
     */
    @ApiOperation(value = "用户修改")
    @PostMapping("/update")
    public JsonResult<Object> userUpdate(@RequestBody @Valid UserModel user) {
        if (!PhoneUtil.checkMobile(user.getPhone())) {
            return JsonResult.error("手机号码格式有误！");
        }

        // 密码为空表示不修改密码，使用原有密码
        if (StrUtil.isEmpty(user.getPassWord())) {
            User existingUser = userService.findById(user.getId());
            if (existingUser != null) {
                user.setPassWord(existingUser.getPassWord());
            }
        } else {
            user.setPassWord(PasswordUtil.encrypt(user.getPassWord()));
        }
        userService.updateUser(user);
        return JsonResult.success();
    }

    /**
     * 删除
     * return
     */
    @ApiOperation(value = "用户删除")
    @PostMapping("/delete")
    public JsonResult<Object> userDelete(int id) {
        userService.deleteUser(id);
        return JsonResult.success();
    }

    @ApiOperation(value = "上传用户头像")
    @PostMapping("/upload-avatar")
    public JsonResult<Map<String, String>> uploadAvatar(@RequestParam("file") MultipartFile file) {
        try {
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return JsonResult.error("只能上传图片文件");
            }
            if (file.getSize() > 5 * 1024 * 1024) {
                return JsonResult.error("图片大小不能超过5MB");
            }

            String fileUrl;

            // 获取当前用户信息
            String username = (String) SecurityUtils.getSubject().getPrincipal();
            User user = userService.getUserByUserName(username);
            String oldAvatar = user != null ? user.getAvatar() : null;

            if (qiniuOssService.isEnabled()) {
                // 按用户ID绑定头像，格式: avatar/user_{userId}.{ext}
                String extName = FileUtils.getExtName(file.getOriginalFilename());
                String key = "avatar/user_" + user.getId() + extName;
                fileUrl = qiniuOssService.upload(file.getBytes(), key, "avatar/");

                // 删除旧头像（如果存在且不是默认头像且与新头像不同）
                if (oldAvatar != null && !oldAvatar.isEmpty()
                        && oldAvatar.contains("qiniu") && !oldAvatar.equals(fileUrl)) {
                    qiniuOssService.delete(oldAvatar);
                }
            } else {
                String originalFilename = file.getOriginalFilename();
                String extension = originalFilename != null && originalFilename.contains(".")
                        ? originalFilename.substring(originalFilename.lastIndexOf(".")) : ".jpg";
                String newFileName = "user_" + user.getId() + extension;

                String uploadDir = uploadLocalPath + "avatar/";
                File dir = new File(uploadDir);
                if (!dir.exists()) dir.mkdirs();

                // 删除旧头像文件
                if (oldAvatar != null && !oldAvatar.isEmpty() && oldAvatar.contains("/avatar/")) {
                    String oldFileName = oldAvatar.substring(oldAvatar.lastIndexOf("/") + 1);
                    File oldFile = new File(uploadDir, oldFileName);
                    if (oldFile.exists() && !oldFileName.equals(newFileName)) {
                        oldFile.delete();
                    }
                }

                File dest = new File(dir, newFileName);
                file.transferTo(dest.getAbsoluteFile());

                fileUrl = "/blog/uploadFile/avatar/" + newFileName;
            }

            // 更新当前用户头像
            if (user != null) {
                UserModel userModel = new UserModel();
                userModel.setId(user.getId());
                userModel.setUserName(user.getUserName());
                userModel.setPassWord(user.getPassWord());
                userModel.setEmail(user.getEmail());
                userModel.setLastLoginTime(user.getLastLoginTime());
                userModel.setPhone(user.getPhone());
                userModel.setNickname(user.getNickname());
                userModel.setAvatar(fileUrl);
                userService.updateUser(userModel);
            }

            Map<String, String> result = new HashMap<>();
            result.put("url", fileUrl);
            return JsonResult.success(result);
        } catch (Exception e) {
            log.error("上传用户头像失败", e);
            return JsonResult.error("上传失败: " + e.getMessage());
        }
    }

}

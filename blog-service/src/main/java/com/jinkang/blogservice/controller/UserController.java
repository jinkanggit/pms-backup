package com.jinkang.blogservice.controller;

import cn.hutool.core.util.StrUtil;
import com.jinkang.blogservice.entity.LoginOperationLog;
import com.jinkang.blogservice.entity.User;
import com.jinkang.blogservice.enumerate.ErrorCodeEnum;
import com.jinkang.blogservice.model.LoginModel;
import com.jinkang.blogservice.model.LoginOperationLogModel;
import com.jinkang.blogservice.model.UserModel;
import com.jinkang.blogservice.service.LoginOperationLogService;
import com.jinkang.blogservice.service.UserService;
import com.jinkang.blogservice.util.*;
import eu.bitwalker.useragentutils.UserAgent;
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
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Api(tags = "用户管理")
@RestController
@Slf4j
@RequestMapping("/user")
public class UserController {

    @Resource
    UserService userService;

    @Resource
    LoginOperationLogService loginOperationLogService;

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
            getLoginInfoLog(loginModel, 0);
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
            getLoginInfoLog(loginModel, 1);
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
        ret.put("avatar", "https://wpimg.wallstcn.com/f778738c-e4f8-4870-b634-56703b4acafe.gif");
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
    public JsonResult<Object> list() {
        List<User> userList = userService.findAll();
        // 清除密码字段，前端不应获取密码
        userList.forEach(u -> u.setPassWord(null));
        return JsonResult.success(userList);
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

        if (!PhoneUtil.checkMobile(user.getPhone())) {
            return JsonResult.error("手机号码格式有误！");
        }

        user.setPassWord(MD5Util.MD5(user.getPassWord()));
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
            user.setPassWord(MD5Util.MD5(user.getPassWord()));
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

    public void getLoginInfoLog(LoginModel loginModel, Integer status) {
        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = (HttpServletRequest) Objects.requireNonNull(requestAttributes).resolveReference(RequestAttributes.REFERENCE_REQUEST);
        //解析agent字符串
        UserAgent userAgent = UserAgent.parseUserAgentString(ServletUtils.getRequest().getHeader("User-Agent"));

        //登录账号
        LoginOperationLog loginOperationLog = new LoginOperationLog();
        loginOperationLog.setLoginName(loginModel.getUserName());

        //登录IP地址
        String ipAddr = IpUtil.getIpAddr(request);
        loginOperationLog.setIpAddress(ipAddr);
        //登录地点
        String ipInfo = IpUtil.getIpInfo(ipAddr);
        loginOperationLog.setLoginLocation(ipInfo);
        //浏览器类型
        String browser = userAgent.getBrowser().getName();
        loginOperationLog.setBrowserType(browser);
        //操作系统
        String os = userAgent.getOperatingSystem().getName();
        loginOperationLog.setOs(os);
        //登录状态
        loginOperationLog.setLoginStatus(status);
        LoginOperationLogModel loginOperationLogModel = new LoginOperationLogModel();
        BeanUtils.copyProperties(loginOperationLog, loginOperationLogModel);
        loginOperationLogService.saveOperationLog(loginOperationLogModel);
    }

}

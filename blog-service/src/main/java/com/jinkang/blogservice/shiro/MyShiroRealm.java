package com.jinkang.blogservice.shiro;

import com.jinkang.blogservice.entity.User;
import com.jinkang.blogservice.model.UserModel;
import com.jinkang.blogservice.service.UserService;
import com.jinkang.blogservice.util.PasswordUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.authc.*;
import org.apache.shiro.authz.AuthorizationInfo;
import org.apache.shiro.authz.SimpleAuthorizationInfo;
import org.apache.shiro.realm.AuthorizingRealm;
import org.apache.shiro.subject.PrincipalCollection;

import javax.annotation.Resource;

@Slf4j
public class MyShiroRealm extends AuthorizingRealm {

    @Resource
    private UserService userService;

    @Override
    protected AuthorizationInfo doGetAuthorizationInfo(PrincipalCollection principalCollection) {
        String username = (String) principalCollection.getPrimaryPrincipal();
        SimpleAuthorizationInfo authorizationInfo = new SimpleAuthorizationInfo();

        // 从数据库查询用户角色，当前系统为单用户系统，默认赋予admin角色
        // TODO: 后续支持多角色时，从User实体读取role字段
        User user = userService.getUserByUserName(username);
        if (user != null) {
            String role = user.getRole();
            if (role == null || role.isEmpty()) {
                role = "admin"; // 默认角色
            }
            authorizationInfo.addRole(role);
            authorizationInfo.addStringPermission("/" + role);
        } else {
            authorizationInfo.addRole("admin");
            authorizationInfo.addStringPermission("/admin");
        }
        return authorizationInfo;
    }

    @Override
    public void clearCache(PrincipalCollection principalCollection) {
        super.clearCache(principalCollection);
    }

    @Override
    protected AuthenticationInfo doGetAuthenticationInfo(AuthenticationToken authenticationToken) throws AuthenticationException {
        log.info("身份认证中...");
        // 获取输入的账号
        String userName = (String) authenticationToken.getPrincipal();
        // 获取输入的密码
        String passWord = new String((char[]) authenticationToken.getCredentials());

        //通过userName从数据库中查找 User对象
        User user = userService.getUserByUserName(userName);

        if (user == null) {
            throw new AccountException("用户名或密码不正确！");
        }

        // 使用PasswordUtil校验密码（兼容MD5和BCrypt）
        if (!PasswordUtil.checkPassword(passWord, user.getPassWord())) {
            throw new AccountException("用户名或密码不正确！");
        }

        // 如果是旧版MD5密码，自动迁移为BCrypt
        if (PasswordUtil.isLegacyMD5(user.getPassWord())) {
            try {
                String newBCryptHash = PasswordUtil.encrypt(passWord);
                UserModel userModel = new UserModel();
                userModel.setId(user.getId());
                userModel.setUserName(user.getUserName());
                userModel.setPassWord(newBCryptHash);
                userModel.setEmail(user.getEmail());
                userModel.setLastLoginTime(user.getLastLoginTime());
                userModel.setPhone(user.getPhone());
                userModel.setNickname(user.getNickname());
                userModel.setAvatar(user.getAvatar());
                userService.updateUser(userModel);
                log.info("用户 {} 的密码已从MD5自动迁移为BCrypt", userName);
            } catch (Exception e) {
                log.warn("密码迁移失败，不影响登录: {}", e.getMessage());
            }
        }

        SimpleAuthenticationInfo authorizationInfo = new SimpleAuthenticationInfo(
                user.getUserName(),
                authenticationToken.getCredentials(),
                null,
                getName()
        );

        return authorizationInfo;
    }
}

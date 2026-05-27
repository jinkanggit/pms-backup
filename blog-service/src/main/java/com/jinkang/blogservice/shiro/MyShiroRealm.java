package com.jinkang.blogservice.shiro;

import com.jinkang.blogservice.entity.User;
import com.jinkang.blogservice.service.UserService;
import com.jinkang.blogservice.util.MD5Util;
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
        log.info("开始查询数据库！");
        SimpleAuthorizationInfo authorizationInfo = new SimpleAuthorizationInfo();

        // 查询用户名称 & 添加角色和权限
//        String name = (String) principalCollection.getPrimaryPrincipal();
//        User user = userService.getUserByUserName(name);
//        List<String> roleNameList = new ArrayList<>();
//        List<String> permissionNameList = new ArrayList<>();
//        for (Role role : user.getRoles()) {
//            roleNameList.add(role.getRoleName());
//            for (Permission permission : role.getPermissions()) {
//                permissionNameList.add(role.getRoleName() + ":" + permission.getPermissionName());
//            }
//        }

        // 模拟数据库查询出来的用户角色
        String rolePermission = "/admin";
        authorizationInfo.addRole("admin");
        authorizationInfo.addStringPermission(rolePermission);
        log.info("查询数据库结束！");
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

        String s = MD5Util.MD5(passWord);
        if (user == null || !user.getPassWord().equalsIgnoreCase(s)) {
            throw new AccountException("用户名或密码不正确！");
        }

        SimpleAuthenticationInfo authorizationInfo = new SimpleAuthenticationInfo(
                user.getUserName(),
                user.getPassWord(),
                null,
                getName()
        );

        return authorizationInfo;
    }
}

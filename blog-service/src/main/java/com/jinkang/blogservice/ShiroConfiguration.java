package com.jinkang.blogservice;


import com.jinkang.blogservice.shiro.MySessionManager;
import com.jinkang.blogservice.shiro.MyShiroRealm;
import com.jinkang.blogservice.shiro.ShiroLoginFilter;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.mgt.SecurityManager;
import org.apache.shiro.session.mgt.SessionManager;
import org.apache.shiro.session.mgt.eis.MemorySessionDAO;
import org.apache.shiro.spring.security.interceptor.AuthorizationAttributeSourceAdvisor;
import org.apache.shiro.spring.web.ShiroFilterFactoryBean;
import org.apache.shiro.web.mgt.DefaultWebSecurityManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.servlet.Filter;
import java.util.LinkedHashMap;
import java.util.Map;

@Configuration
@Slf4j
public class ShiroConfiguration {

    @Bean
    public ShiroFilterFactoryBean shiroFilter(SecurityManager securityManager) {
        log.info("ShiroConfiguration.shirFilter()");

        ShiroFilterFactoryBean shiroFilterFactoryBean = new ShiroFilterFactoryBean();
        shiroFilterFactoryBean.setSecurityManager(securityManager);

        // 注册自定义认证过滤器，未登录时返回JSON而非302重定向
        Map<String, Filter> filters = new LinkedHashMap<>();
        filters.put("authc", new ShiroLoginFilter());
        shiroFilterFactoryBean.setFilters(filters);

        //拦截器
        Map<String, String> filterChainDefinitionMap = new LinkedHashMap<>();
        // 该logout配置就是个陷阱，配置反而前端出现302
//        filterChainDefinitionMap.put("/user/logout", "logout");
        // 配置不会被拦截的链接 顺序判断
        filterChainDefinitionMap.put("/user/logout", "anon");
        filterChainDefinitionMap.put("/static/**", "anon");
        filterChainDefinitionMap.put("/user/login", "anon");

        // 上传文件访问路径（图片/头像/背景图展示需要）
        filterChainDefinitionMap.put("/blog/uploadFile/articles/**", "anon");
        filterChainDefinitionMap.put("/blog/uploadFile/login/**", "anon");
        filterChainDefinitionMap.put("/blog/uploadFile/avatar/**", "anon");
        filterChainDefinitionMap.put("/uploadFile/articles/**", "anon");
        filterChainDefinitionMap.put("/uploadFile/login/**", "anon");
        filterChainDefinitionMap.put("/uploadFile/avatar/**", "anon");

        // 登录页背景图配置（登录页未认证时需要读取）
        filterChainDefinitionMap.put("/api/system/config/value/login.background.image", "anon");
        filterChainDefinitionMap.put("/api/system/config/value/login.background.enabled", "anon");

        // 以下接口需要认证才能访问（移除匿名访问配置）
        // /user/create - 仅管理员可创建用户
        // /article/upload - 需要登录后上传
        // /database/download/** - 数据库备份下载需认证
        // /api/ai/** - AI接口需认证，防止费用滥用
        // /api/system/config/** - 系统配置含敏感信息需认证
        // /api/system/scheduled-task/** - 定时任务管理需认证
        // /api/task-log/** - 任务日志需认证
        // /rss/** - RSS管理需认证

        filterChainDefinitionMap.put("/**", "authc");
        //配置shiro默认登录界面地址，前后端分离中登录界面跳转应由前端路由控制，后台仅返回json数据
//        filterChainDefinitionMap.put("/user/unauth", "anon");

        shiroFilterFactoryBean.setLoginUrl("/user/unauth");

        shiroFilterFactoryBean.setFilterChainDefinitionMap(filterChainDefinitionMap);
        return shiroFilterFactoryBean;
    }

    /**
     * 创建 Realm
     *
     * @Bean 的作用： 将该方法返回的对象放入spring容器
     */
    @Bean
    public MyShiroRealm myShiroRealm() {
        MyShiroRealm myShiroRealm = new MyShiroRealm();
        // 密码校验在MyShiroRealm.doGetAuthenticationInfo中通过PasswordUtil处理
        // 不再使用HashedCredentialsMatcher
        return myShiroRealm;
    }

    @Bean
    public SecurityManager securityManager() {
        DefaultWebSecurityManager securityManager = new DefaultWebSecurityManager();
        securityManager.setRealm(myShiroRealm());
        // 自定义session管理
        securityManager.setSessionManager(sessionManager());
        return securityManager;
    }


    @Bean
    public SessionManager sessionManager() {
        MySessionManager mySessionManager = new MySessionManager();
        mySessionManager.setSessionIdUrlRewritingEnabled(false);
        mySessionManager.setSessionValidationSchedulerEnabled(true);
        // session超时时间：30分钟（单位：毫秒）
        mySessionManager.setGlobalSessionTimeout(1800000);
        // 使用内存存储Session
        mySessionManager.setSessionDAO(new MemorySessionDAO());

        return mySessionManager;
    }

    /**
     * 开启aop注解支持
     *
     * @param securityManager
     * @return
     */
    @Bean
    public AuthorizationAttributeSourceAdvisor authorizationAttributeSourceAdvisor(SecurityManager securityManager) {
        AuthorizationAttributeSourceAdvisor authorizationAttributeSourceAdvisor = new AuthorizationAttributeSourceAdvisor();
        authorizationAttributeSourceAdvisor.setSecurityManager(securityManager);
        return authorizationAttributeSourceAdvisor;
    }
}

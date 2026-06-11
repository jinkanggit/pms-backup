package com.jinkang.blogservice.util;

import cn.hutool.core.convert.Convert;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * Servlet工具类
 * 提供HttpServletRequest、HttpServletResponse、HttpSession的便捷获取方法
 * author: Jinking
 */
public class ServletUtils {

    /**
     * 获取请求参数（String类型）
     *
     * @param name 参数名
     * @return 参数值
     */
    public static String getParameter(String name) {
        return getRequest().getParameter(name);
    }

    /**
     * 获取请求参数（String类型，带默认值）
     *
     * @param name         参数名
     * @param defaultValue 默认值
     * @return 参数值，不存在则返回默认值
     */
    public static String getParameter(String name, String defaultValue) {
        return Convert.toStr(getRequest().getParameter(name), defaultValue);
    }

    /**
     * 获取请求参数（Integer类型）
     *
     * @param name 参数名
     * @return 参数值，转换失败返回null
     */
    public static Integer getParameterToInt(String name) {
        return Convert.toInt(getRequest().getParameter(name));
    }

    /**
     * 获取请求参数（Integer类型，带默认值）
     *
     * @param name         参数名
     * @param defaultValue 默认值
     * @return 参数值，不存在或转换失败返回默认值
     */
    public static Integer getParameterToInt(String name, Integer defaultValue) {
        return Convert.toInt(getRequest().getParameter(name), defaultValue);
    }

    /**
     * 获取当前HttpServletRequest对象
     *
     * @return HttpServletRequest实例
     */
    public static HttpServletRequest getRequest() {
        return getRequestAttributes().getRequest();
    }

    /**
     * 获取当前HttpServletResponse对象
     *
     * @return HttpServletResponse实例
     */
    public static HttpServletResponse getResponse() {
        return getRequestAttributes().getResponse();
    }

    /**
     * 获取当前HttpSession对象
     *
     * @return HttpSession实例
     */
    public static HttpSession getSession() {
        return getRequest().getSession();
    }

    /**
     * 获取ServletRequestAttributes对象
     *
     * @return ServletRequestAttributes实例
     */
    public static ServletRequestAttributes getRequestAttributes() {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        return (ServletRequestAttributes) attributes;
    }
}
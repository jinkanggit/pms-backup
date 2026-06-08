package com.jinkang.blogservice.shiro;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jinkang.blogservice.util.JsonResult;
import org.apache.shiro.web.filter.authc.FormAuthenticationFilter;

import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 自定义Shiro认证过滤器
 * 未登录时直接返回JSON，而不是302重定向
 */
public class ShiroLoginFilter extends FormAuthenticationFilter {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected boolean onAccessDenied(ServletRequest request, ServletResponse response) throws Exception {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        // 如果是OPTIONS请求（CORS预检），直接放行
        if ("OPTIONS".equals(httpRequest.getMethod())) {
            return true;
        }

        httpResponse.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

        // 检查是否是 SSE 请求
        String acceptHeader = httpRequest.getHeader("Accept");
        if (acceptHeader != null && acceptHeader.contains("text/event-stream")) {
            // SSE 请求，返回 SSE 格式的错误
            httpResponse.setContentType("text/event-stream;charset=UTF-8");
            httpResponse.getWriter().write("data: {\"error\":\"未登录或登录已过期\"}\n\n");
        } else {
            // 普通请求，返回 JSON
            httpResponse.setContentType("application/json;charset=UTF-8");
            JsonResult<Object> result = new JsonResult<>();
            result.setCode(100);
            result.setMsg("未登录或登录已过期");
            httpResponse.getWriter().write(objectMapper.writeValueAsString(result));
        }

        httpResponse.getWriter().flush();

        return false;
    }
}

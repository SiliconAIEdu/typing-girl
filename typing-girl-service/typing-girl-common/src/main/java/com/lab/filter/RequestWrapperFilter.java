package com.lab.filter;

import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.server.ResponseStatusException;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Locale;

import org.springframework.http.MediaType;

/**
 * 仅包装 API 请求体，表单和文件上传由 Servlet 容器解析。
 */
public class RequestWrapperFilter extends OncePerRequestFilter {
    /**
     * 无请求类型、表单及 multipart 请求保留原始流。
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String type = request.getContentType();
        if (type == null) {
            return true;
        }
        String normalized = type.toLowerCase(Locale.ROOT);
        return normalized.startsWith("multipart/") || normalized.startsWith(MediaType.APPLICATION_FORM_URLENCODED_VALUE);
    }

    /**
     * 缓存完成后继续执行过滤链；超过上限时终止请求。
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws IOException, ServletException {
        ReadableRequestWrapper wrapper;
        try {
            wrapper = new ReadableRequestWrapper(request);
        } catch (ResponseStatusException ex) {
            logger.error("请求体超出缓存上限", ex);
            response.sendError(ex.getStatus().value());
            return;
        }
        chain.doFilter(wrapper, response);
    }
}

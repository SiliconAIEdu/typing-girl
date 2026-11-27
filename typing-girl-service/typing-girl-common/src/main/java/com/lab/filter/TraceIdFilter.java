package com.lab.filter;

import org.slf4j.MDC;
import org.springframework.web.filter.GenericFilterBean;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.UUID;
import java.util.regex.Pattern;

import static com.lab.constant.TraceConstants.TRACE_ID;

/**
 * 在鉴权和异常处理之前绑定流水号，同一请求的后续分派复用该值。
 */
public class TraceIdFilter extends GenericFilterBean {
    private static final Pattern SAFE_TRACE_ID = Pattern.compile("[A-Za-z0-9._-]{1,128}");
    private static final String REQUEST_ATTRIBUTE = TraceIdFilter.class.getName() + ".traceId";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        String traceId = (String) request.getAttribute(REQUEST_ATTRIBUTE);
        if (traceId == null) {
            String header = ((HttpServletRequest) request).getHeader(TRACE_ID);
            traceId = header != null && SAFE_TRACE_ID.matcher(header).matches()
                    ? header : UUID.randomUUID().toString().replace("-", "");
            request.setAttribute(REQUEST_ATTRIBUTE, traceId);
        }

        String previous = MDC.get(TRACE_ID);
        MDC.put(TRACE_ID, traceId);
        try {
            chain.doFilter(request, response);
        } finally {
            if (previous == null) {
                MDC.remove(TRACE_ID);
            } else {
                MDC.put(TRACE_ID, previous);
            }
        }
    }
}

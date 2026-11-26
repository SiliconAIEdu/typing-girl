package com.lab.filter;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.*;

class RequestWrapperFilterTest {
    /**
     * 下游组件与控制器均可完整读取 UTF-8 正文。
     */
    @Test
    void replaysBody() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setContentType("application/json");
        String body = "{\"name\":\"玩家\"}";
        request.setContent(body.getBytes(StandardCharsets.UTF_8));
        new RequestWrapperFilter().doFilter(request, new MockHttpServletResponse(), (wrapped, response) -> {
            assertEquals(body, wrapped.getReader().readLine());
            assertArrayEquals(request.getContentAsByteArray(), wrapped.getInputStream().readAllBytes());
        });
    }

    /**
     * 表单保持原对象，过大正文不会进入业务处理。
     */
    @Test
    void preservesFormsAndLimitsCachedBodies() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        RequestWrapperFilter filter = new RequestWrapperFilter();
        for (String type : new String[]{"multipart/form-data", "application/x-www-form-urlencoded"}) {
            request.setContentType(type);
            filter.doFilter(request, new MockHttpServletResponse(), (wrapped, response) -> assertSame(request, wrapped));
        }
        request.setContentType("application/json");
        request.setContent(new byte[ReadableRequestWrapper.MAX_BODY_BYTES + 1]);
        MockHttpServletResponse response = new MockHttpServletResponse();
        filter.doFilter(request, response, (wrapped, ignored) -> fail());
        assertEquals(413, response.getStatus());
    }
}

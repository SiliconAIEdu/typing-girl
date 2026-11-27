package com.lab.handler;

import com.lab.web.domain.Result;
import com.lab.exception.GlobalException;
import org.junit.jupiter.api.Test;
import java.util.Locale;
import org.springframework.context.i18n.LocaleContext;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.beans.ConversionNotSupportedException;
import org.springframework.web.method.annotation.ExceptionHandlerMethodResolver;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.*;

class BaseGlobalExceptionHandlerTest {
    /** 中文客户端收到统一的服务器错误，异常细节只写入日志。 */
    @Test
    void returnsDefaultServerError() {
        LocaleContext previous = LocaleContextHolder.getLocaleContext();
        try {
            LocaleContextHolder.setLocale(Locale.SIMPLIFIED_CHINESE);
            MockHttpServletResponse response = new MockHttpServletResponse();
            Result<String> result = new BaseGlobalExceptionHandler().handleUnexpected(new Exception("private cause"), response);
            assertEquals(500, response.getStatus());
            assertEquals(500, result.getCode());
            assertEquals("服务器异常", result.getMsg());
        } finally {
            LocaleContextHolder.setLocaleContext(previous);
        }
    }

    /** 验证 MVC 选择兜底方法，同时保留专用状态异常处理。 */
    @Test
    void resolvesUnexpectedExceptionsIndependently() {
        ExceptionHandlerMethodResolver resolver = new ExceptionHandlerMethodResolver(BaseGlobalExceptionHandler.class);
        assertEquals("handleUnexpected", resolver.resolveMethodByExceptionType(IllegalStateException.class).getName());
        assertEquals("handleStatus", resolver.resolveMethodByExceptionType(ResponseStatusException.class).getName());
        assertEquals("handleServerBindingError", resolver.resolveMethodByExceptionType(ConversionNotSupportedException.class).getName());
    }

    /**
     * 业务码和公开提示进入响应，内部明细与根因保留在异常上。
     */
    @Test
    void returnsOnlyPublicBusinessError() {
        IllegalStateException cause = new IllegalStateException("private cause");
        GlobalException exception = new GlobalException(10001, cause, "username").setDetailMessage("private details");
        MockHttpServletResponse response = new MockHttpServletResponse();
        Result<String> result = new BaseGlobalExceptionHandler().handleGlobalException(exception, response);
        assertEquals(400, response.getStatus());
        assertEquals(10001, result.getCode());
        assertTrue(result.getMsg().contains("username"));
        assertSame(cause, exception.getCause());
        assertFalse(result.getMsg().contains("private"));
    }
}

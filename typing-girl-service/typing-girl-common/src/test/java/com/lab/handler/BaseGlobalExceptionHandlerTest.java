package com.lab.handler;

import com.lab.web.domain.Result;
import com.lab.exception.GlobalException;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.*;

class BaseGlobalExceptionHandlerTest {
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

package com.lab.handler;

import com.lab.web.domain.Result;
import com.lab.exception.GlobalException;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;

class BaseGlobalExceptionHandlerTest {
    /**
     * 业务码和公开提示进入响应，内部明细与根因保留在异常上。
     */
    @Test
    void returnsOnlyPublicBusinessError() {
        IllegalStateException cause = new IllegalStateException("private cause");
        GlobalException exception = new GlobalException(10001, cause, "username").setDetailMessage("private details");
        ResponseEntity<Result<Void>> response = new BaseGlobalExceptionHandler().handleGlobalException(exception);
        assertEquals(400, response.getStatusCodeValue());
        assertEquals(10001, response.getBody().getCode());
        assertTrue(response.getBody().getMsg().contains("username"));
        assertSame(cause, exception.getCause());
        assertFalse(response.getBody().getMsg().contains("private"));
    }
}

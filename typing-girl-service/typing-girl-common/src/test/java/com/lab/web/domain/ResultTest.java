package com.lab.web.domain;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;

import static org.junit.jupiter.api.Assertions.*;

class ResultTest {
    /**
     * 成功、空数据和错误保持相同的响应结构。
     */
    @Test
    void serializesEnvelopeAndClearsDataOnFailure() {
        ObjectMapper objectMapper = new ObjectMapper();
        try (MDC.MDCCloseable ignored = MDC.putCloseable("traceId", "request-1")) {
            Result<String> result = Result.successful("value");
            JsonNode json = objectMapper.valueToTree(result);
            assertEquals(4, json.size());
            assertEquals(0, json.get("code").intValue());
            assertEquals("success", json.get("msg").textValue());
            assertEquals("value", json.get("data").textValue());
            assertEquals("request-1", json.get("traceId").textValue());
            assertNull(result.error(401).getData());
            assertFalse(result.success());
            assertTrue(Result.successful().success());
        }
    }
}

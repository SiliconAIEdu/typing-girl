package com.lab.filter;

import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static com.lab.constant.TraceConstants.TRACE_ID;
import static org.junit.jupiter.api.Assertions.*;

class TraceIdFilterTest {
    @Test
    void retainsIdAcrossErrorDispatchAndClearsThreadAfterFailure() throws Exception {
        var filter = new TraceIdFilter();
        var request = new MockHttpServletRequest();
        var response = new MockHttpServletResponse();
        String[] first = new String[1];
        assertThrows(IllegalStateException.class, () -> filter.doFilter(request, response, (req, res) -> {
            first[0] = MDC.get(TRACE_ID);
            throw new IllegalStateException();
        }));
        assertNull(MDC.get(TRACE_ID));
        assertTrue(first[0].matches("[a-f0-9]{32}"));
        filter.doFilter(request, response, (req, res) -> assertEquals(first[0], MDC.get(TRACE_ID)));
    }
}

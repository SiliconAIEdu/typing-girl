package com.lab.util;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;

class UserUtilsTest {
    @AfterEach
    void clearRequest() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void readsOnlyAuthenticatedSession() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
        assertEquals(HttpStatus.UNAUTHORIZED, assertThrows(ResponseStatusException.class, UserUtils::getCurrentUserId).getStatus());
        assertNull(request.getSession(false));
        String previous = request.getSession().getId();
        UserUtils.bindAuthenticatedUser(request, 42L);
        assertNotEquals(previous, request.getSession().getId());
        assertEquals(42L, UserUtils.getCurrentUserId());
        request.getSession().invalidate();
        assertThrows(ResponseStatusException.class, UserUtils::getCurrentUserId);
    }
}

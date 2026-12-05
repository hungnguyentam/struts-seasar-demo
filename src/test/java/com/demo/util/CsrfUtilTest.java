package com.demo.util;

import org.junit.Test;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class CsrfUtilTest {

    @Test
    public void issue_shouldCreateBoundSessionToken() {
        HttpSession session = mock(HttpSession.class);

        String token = CsrfUtil.issue(session);

        assertNotNull(token);
        assertTrue(token.length() >= 43);
    }

    @Test
    public void isValid_shouldAcceptMatchingTokenOnly() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpSession session = mock(HttpSession.class);
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute(CsrfUtil.SESSION_KEY)).thenReturn("valid-token");
        when(request.getParameter("csrfToken")).thenReturn("valid-token");

        assertTrue(CsrfUtil.isValid(request));
    }

    @Test
    public void isValid_shouldRejectMissingOrMismatchedToken() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpSession session = mock(HttpSession.class);
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute(CsrfUtil.SESSION_KEY)).thenReturn("valid-token");
        when(request.getParameter("csrfToken")).thenReturn("wrong-token");

        assertFalse(CsrfUtil.isValid(request));

        when(request.getParameter("csrfToken")).thenReturn(null);
        assertFalse(CsrfUtil.isValid(request));
    }
}

package com.demo.action;

import com.demo.service.RememberMeService;
import org.junit.Test;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class LogoutActionTest {

    @Test
    public void execute_shouldInvalidateExistingSession() {
        LogoutAction action = new LogoutAction(mock(RememberMeService.class));
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        when(request.getMethod()).thenReturn("POST");
        when(request.getParameter("csrfToken")).thenReturn("csrf-token");
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute(com.demo.util.CsrfUtil.SESSION_KEY))
                .thenReturn("csrf-token");
        action.setServletRequest(request);
        action.setServletResponse(response);

        assertEquals("success", action.execute());
        verify(session).invalidate();
    }

    @Test
    public void execute_shouldIgnoreMissingSession() {
        LogoutAction action = new LogoutAction(mock(RememberMeService.class));
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        when(request.getMethod()).thenReturn("POST");
        when(request.getParameter("csrfToken")).thenReturn("csrf-token");
        when(request.getSession(false)).thenReturn(null);
        action.setServletRequest(request);
        action.setServletResponse(response);

        assertEquals("forbidden", action.execute());
    }

    @Test
    public void execute_shouldRevokeRememberCookie() {
        RememberMeService rememberMeService = mock(RememberMeService.class);
        LogoutAction action = new LogoutAction(rememberMeService);
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        when(request.getMethod()).thenReturn("POST");
        when(request.getParameter("csrfToken")).thenReturn("csrf-token");
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute(com.demo.util.CsrfUtil.SESSION_KEY))
                .thenReturn("csrf-token");
        when(request.getCookies()).thenReturn(new javax.servlet.http.Cookie[] {
                new javax.servlet.http.Cookie("remember_me", "selector:validator")
        });
        action.setServletRequest(request);
        action.setServletResponse(response);

        assertEquals("success", action.execute());
        verify(rememberMeService).revoke("selector:validator");
        verify(session).invalidate();
        verify(response).addHeader(org.mockito.ArgumentMatchers.eq("Set-Cookie"),
                org.mockito.ArgumentMatchers.contains("Max-Age=0"));
    }

    @Test
    public void execute_shouldRejectMissingCsrfToken() {
        LogoutAction action = new LogoutAction(mock(RememberMeService.class));
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        when(request.getMethod()).thenReturn("POST");
        when(request.getParameter("csrfToken")).thenReturn(null);
        action.setServletRequest(request);
        action.setServletResponse(response);

        assertEquals("forbidden", action.execute());
        verify(response).setStatus(403);
    }

    @Test
    public void execute_shouldRejectGetRequest() {
        LogoutAction action = new LogoutAction(mock(RememberMeService.class));
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        when(request.getMethod()).thenReturn("GET");
        action.setServletRequest(request);
        action.setServletResponse(response);

        assertEquals("forbidden", action.execute());
        verify(response).setStatus(403);
    }
}

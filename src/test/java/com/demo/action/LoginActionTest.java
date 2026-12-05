package com.demo.action;

import com.demo.model.User;
import com.demo.service.AuthService;
import com.demo.service.RememberMeService;
import org.junit.Before;
import org.junit.Test;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class LoginActionTest {

    private AuthService authService;
    private LoginAction action;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession oldSession;
    private HttpSession newSession;
    private RememberMeService rememberMeService;

    @Before
    public void setUp() {
        authService = mock(AuthService.class);
        rememberMeService = mock(RememberMeService.class);
        action = new LoginAction(authService, rememberMeService);
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        oldSession = mock(HttpSession.class);
        newSession = mock(HttpSession.class);
        when(request.getSession(true)).thenReturn(newSession);
        when(request.getParameter("csrfToken")).thenReturn("csrf-token");
        when(oldSession.getAttribute(com.demo.util.CsrfUtil.SESSION_KEY))
                .thenReturn("csrf-token");
        action.setServletRequest(request);
        action.setServletResponse(response);
    }

    @Test
    public void get_shouldReturnInputAndNoMessage() {
        when(request.getMethod()).thenReturn("GET");

        assertEquals("input", action.execute());
        assertNull(action.getMessage());
    }

    @Test
    public void get_shouldRedirectWhenAlreadyLoggedIn() {
        when(request.getMethod()).thenReturn("GET");
        when(request.getSession(false)).thenReturn(oldSession);
        when(oldSession.getAttribute("currentUser")).thenReturn(new User());

        assertEquals("success", action.execute());
        assertEquals("/", action.getRedirectTarget());
    }

    @Test
    public void post_shouldCreateNewSessionAndRedirectToSafeReturnUrl() {
        when(request.getMethod()).thenReturn("POST");
        when(request.getSession(false)).thenReturn(oldSession);
        when(request.getSession(true)).thenReturn(newSession);
        when(request.getContextPath()).thenReturn("/demo");

        User user = new User();
        when(authService.login("alice", "Password123")).thenReturn(user);
        action.setUsernameOrEmail("alice");
        action.setPassword("Password123");
        action.setReturnUrl("/users");

        assertEquals("success", action.execute());
        verify(oldSession).invalidate();
        verify(newSession).setAttribute("currentUser", user);
        assertEquals("/users", action.getRedirectTarget());
    }

    @Test
    public void post_shouldRejectUnsafeReturnUrl() {
        when(request.getMethod()).thenReturn("POST");
        when(request.getSession(false)).thenReturn(oldSession);
        when(request.getSession(true)).thenReturn(newSession);

        User user = new User();
        when(authService.login("alice", "Password123")).thenReturn(user);
        action.setUsernameOrEmail("alice");
        action.setPassword("Password123");
        action.setReturnUrl("//evil.com");

        assertEquals("success", action.execute());
        assertEquals("/", action.getRedirectTarget());
    }

    @Test
    public void post_shouldKeepMessageAndReturnUrlOnFailure() {
        when(request.getMethod()).thenReturn("POST");
        when(request.getSession(false)).thenReturn(oldSession);
        when(authService.login("alice", "WrongPassword")).thenReturn(null);
        action.setUsernameOrEmail("alice");
        action.setPassword("WrongPassword");
        action.setReturnUrl("/users");

        assertEquals("input", action.execute());
        assertEquals("Tên đăng nhập/email hoặc mật khẩu không đúng.", action.getMessage());
        assertEquals("/users", action.getReturnUrl());
        assertNotNull(action.getCsrfToken());
        assertSame(null, action.getRedirectTarget());
    }

    @Test
    public void post_shouldRejectMissingCsrfToken() {
        when(request.getMethod()).thenReturn("POST");
        when(request.getParameter("csrfToken")).thenReturn(null);

        action.setUsernameOrEmail("alice");
        action.setPassword("Password123");

        assertEquals("forbidden", action.execute());
        verify(response).setStatus(403);
    }

    @Test
    public void post_shouldIssueRememberCookieWhenChecked() {
        when(request.getMethod()).thenReturn("POST");
        when(request.getSession(false)).thenReturn(oldSession);
        when(request.getSession(true)).thenReturn(newSession);
        when(request.getContextPath()).thenReturn("/demo");
        when(request.isSecure()).thenReturn(false);

        User user = new User();
        user.setId(42);
        when(authService.login("alice", "Password123")).thenReturn(user);
        when(rememberMeService.issue(42)).thenReturn("selector:validator");
        action.setUsernameOrEmail("alice");
        action.setPassword("Password123");
        action.setRememberMe(true);

        assertEquals("success", action.execute());
        verify(rememberMeService).issue(42);
        verify(response).addHeader(org.mockito.ArgumentMatchers.eq("Set-Cookie"),
                org.mockito.ArgumentMatchers.contains("remember_me=selector:validator"));
    }

    @Test
    public void post_shouldNotIssueRememberCookieWhenUnchecked() {
        when(request.getMethod()).thenReturn("POST");
        when(request.getSession(false)).thenReturn(oldSession);
        when(request.getSession(true)).thenReturn(newSession);

        User user = new User();
        user.setId(42);
        when(authService.login("alice", "Password123")).thenReturn(user);
        action.setUsernameOrEmail("alice");
        action.setPassword("Password123");
        action.setRememberMe(false);

        assertEquals("success", action.execute());
        verify(rememberMeService, never()).issue(42);
    }

    @Test
    public void post_shouldRevokeExistingRememberCookieWhenUnchecked() {
        when(request.getMethod()).thenReturn("POST");
        when(request.getSession(false)).thenReturn(oldSession);
        when(request.getSession(true)).thenReturn(newSession);
        when(request.getCookies()).thenReturn(new javax.servlet.http.Cookie[] {
                new javax.servlet.http.Cookie("remember_me", "selector:validator")
        });

        User user = new User();
        user.setId(42);
        when(authService.login("alice", "Password123")).thenReturn(user);
        action.setUsernameOrEmail("alice");
        action.setPassword("Password123");
        action.setRememberMe(false);

        assertEquals("success", action.execute());
        verify(rememberMeService).revoke("selector:validator");
        verify(response).addHeader(org.mockito.ArgumentMatchers.eq("Set-Cookie"),
                org.mockito.ArgumentMatchers.contains("Max-Age=0"));
    }
}

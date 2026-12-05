package com.demo.filter;

import com.demo.dao.UserDao;
import com.demo.model.User;
import com.demo.service.RememberMeService;
import org.junit.Before;
import org.junit.Test;

import javax.servlet.FilterChain;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.servlet.http.Cookie;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class AuthFilterTest {

    private AuthFilter filter;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private FilterChain chain;
    private HttpSession session;
    private RememberMeService rememberMeService;
    private UserDao userDao;

    @Before
    public void setUp() throws Exception {
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        chain = mock(FilterChain.class);
        session = mock(HttpSession.class);
        rememberMeService = mock(RememberMeService.class);
        userDao = mock(UserDao.class);
        filter = new AuthFilter(rememberMeService, userDao);

        when(request.getContextPath()).thenReturn("/demo");
        when(request.getRequestURI()).thenReturn("/demo/users");
        when(request.getQueryString()).thenReturn(null);
        when(request.getMethod()).thenReturn("GET");
        when(request.getSession(false)).thenReturn(session);
    }

    @Test
    public void shouldAllowWhitelistWithoutSession() throws Exception {
        String[] whitelist = {
            "/login", "/login.action", "/login.jsp", "/styles.css", "/scripts.js"
        };

        for (String path : whitelist) {
            when(request.getRequestURI()).thenReturn("/demo" + path);
            filter.doFilter(request, response, chain);
        }

        verify(chain, org.mockito.Mockito.times(whitelist.length)).doFilter(request, response);
        verify(response, never()).sendRedirect(org.mockito.Mockito.anyString());
    }

    @Test
    public void shouldAllowAuthenticatedUser() throws Exception {
        when(session.getAttribute("currentUser")).thenReturn(new Object());

        filter.doFilter(request, response, chain);

        verify(chain).doFilter(request, response);
        verify(response, never()).sendRedirect(org.mockito.Mockito.anyString());
    }

    @Test
    public void shouldRedirectGetWithoutSessionWithReturnUrl() throws Exception {
        when(request.getSession(false)).thenReturn(null);

        filter.doFilter(request, response, chain);

        verify(response).sendRedirect("/demo/login?returnUrl=%2Fusers");
        verify(chain, never()).doFilter(request, response);
    }

    @Test
    public void shouldRedirectGetWithoutSessionWithEncodedQuery() throws Exception {
        when(request.getSession(false)).thenReturn(null);
        when(request.getQueryString()).thenReturn("page=2&sort=name");

        filter.doFilter(request, response, chain);

        verify(response).sendRedirect(
            "/demo/login?returnUrl=%2Fusers%3Fpage%3D2%26sort%3Dname");
        verify(chain, never()).doFilter(request, response);
    }

    @Test
    public void shouldRedirectPostWithoutSessionWithoutReturnUrl() throws Exception {
        when(request.getSession(false)).thenReturn(null);
        when(request.getMethod()).thenReturn("POST");

        filter.doFilter(request, response, chain);

        verify(response).sendRedirect("/demo/login");
        verify(chain, never()).doFilter(request, response);
    }

    @Test
    public void shouldProtectRootIndexAndUsersPaths() throws Exception {
        when(request.getSession(false)).thenReturn(null);

        String[] protectedPaths = {"/", "/index.jsp", "/users.jsp"};
        for (String path : protectedPaths) {
            when(request.getRequestURI()).thenReturn("/demo" + path);
            filter.doFilter(request, response, chain);
        }

        verify(response, org.mockito.Mockito.times(protectedPaths.length))
            .sendRedirect(org.mockito.Mockito.contains("/demo/login"));
    }

    @Test
    public void shouldRestoreSessionFromValidRememberCookie() throws Exception {
        HttpSession oldSession = mock(HttpSession.class);
        when(request.getSession(false)).thenReturn(oldSession);
        when(request.getSession(true)).thenReturn(session);
        when(request.getCookies()).thenReturn(new Cookie[] {
                new Cookie("remember_me", "selector:validator")
        });
        RememberMeService.AuthResult result =
                new RememberMeService.AuthResult(42, "selector:newvalidator");
        when(rememberMeService.authenticate("selector:validator")).thenReturn(result);
        User user = new User();
        user.setId(42);
        when(userDao.findById(42)).thenReturn(user);

        filter.doFilter(request, response, chain);

        verify(oldSession).invalidate();
        verify(session).setAttribute("currentUser", user);
        verify(response).addHeader(org.mockito.ArgumentMatchers.eq("Set-Cookie"),
                org.mockito.ArgumentMatchers.contains("remember_me=selector:newvalidator"));
        verify(chain).doFilter(request, response);
    }

    @Test
    public void shouldDeleteCookieAndRedirectWhenRememberAuthenticationFails() throws Exception {
        when(request.getSession(false)).thenReturn(null);
        when(request.getCookies()).thenReturn(new Cookie[] {
                new Cookie("remember_me", "bad:value")
        });
        when(rememberMeService.authenticate("bad:value")).thenReturn(null);

        filter.doFilter(request, response, chain);

        verify(response).addHeader(org.mockito.ArgumentMatchers.eq("Set-Cookie"),
                org.mockito.ArgumentMatchers.contains("Max-Age=0"));
        verify(response).sendRedirect("/demo/login?returnUrl=%2Fusers");
    }

    @Test
    public void shouldRotateRememberCookieEvenWhenSessionIsAuthenticated() throws Exception {
        when(session.getAttribute("currentUser")).thenReturn(new User());
        when(request.getCookies()).thenReturn(new Cookie[] {
                new Cookie("remember_me", "selector:validator")
        });
        RememberMeService.AuthResult result =
                new RememberMeService.AuthResult(42, "selector:newvalidator");
        when(rememberMeService.authenticate("selector:validator")).thenReturn(result);
        User user = new User();
        user.setId(42);
        when(userDao.findById(42)).thenReturn(user);

        filter.doFilter(request, response, chain);

        verify(response).addHeader(org.mockito.ArgumentMatchers.eq("Set-Cookie"),
                org.mockito.ArgumentMatchers.contains("remember_me=selector:newvalidator"));
        verify(chain).doFilter(request, response);
    }
}

package com.demo.filter;

import com.demo.dao.UserDao;
import com.demo.model.User;
import com.demo.service.RememberMeService;
import com.demo.util.CookieUtil;
import com.demo.util.CsrfUtil;
import com.demo.util.ReturnUrls;

import javax.servlet.http.Cookie;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

public class AuthFilter implements Filter {

    private final RememberMeService rememberMeService;
    private final UserDao userDao;

    public AuthFilter() {
        this(new RememberMeService(), new UserDao());
    }

    AuthFilter(RememberMeService rememberMeService, UserDao userDao) {
        this.rememberMeService = rememberMeService;
        this.userDao = userDao;
    }

    @Override
    public void init(FilterConfig filterConfig) {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String path = httpRequest.getRequestURI();
        String contextPath = httpRequest.getContextPath();
        if (contextPath != null && !contextPath.isEmpty()
                && path.startsWith(contextPath)) {
            path = path.substring(contextPath.length());
        }

        if (isWhitelisted(path)) {
            chain.doFilter(request, response);
            return;
        }

        if (isAuthenticated(httpRequest)) {
            rotateRememberCookie(httpRequest, httpResponse);
            chain.doFilter(request, response);
            return;
        }

        if (tryRememberMe(httpRequest, httpResponse)) {
            chain.doFilter(request, response);
            return;
        }

        if (hasRememberCookie(httpRequest)) {
            httpResponse.addHeader("Set-Cookie", CookieUtil.delete(httpRequest));
        }

        String loginUrl = contextPath + "/login";
        if ("GET".equalsIgnoreCase(httpRequest.getMethod())) {
            String returnUrl = ReturnUrls.build(httpRequest);
            if (ReturnUrls.isSafe(returnUrl)) {
                loginUrl += "?returnUrl=" + encode(returnUrl);
            }
        }
        httpResponse.sendRedirect(loginUrl);
    }

    @Override
    public void destroy() {
    }

    private boolean isWhitelisted(String path) {
        return "/login".equals(path)
                || "/login.action".equals(path)
                || "/login.jsp".equals(path)
                || "/styles.css".equals(path)
                || "/scripts.js".equals(path);
    }

    private boolean isAuthenticated(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session != null && session.getAttribute("currentUser") != null;
    }

    private boolean tryRememberMe(HttpServletRequest request,
                                  HttpServletResponse response) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return false;
        }
        for (Cookie cookie : cookies) {
            if (!"remember_me".equals(cookie.getName())) {
                continue;
            }
            RememberMeService.AuthResult result =
                    rememberMeService.authenticate(cookie.getValue());
            if (result == null) {
                return false;
            }
            User user = userDao.findById(result.getUserId());
            if (user == null) {
                rememberMeService.revoke(cookie.getValue());
                return false;
            }
            HttpSession oldSession = request.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }
            HttpSession session = request.getSession(true);
            session.setAttribute("currentUser", user);
            CsrfUtil.issue(session);
            long maxAge = Math.max(0,
                    (result.getExpiresAt().getTime()
                            - System.currentTimeMillis()) / 1000);
            response.addHeader("Set-Cookie",
                    CookieUtil.build(request,
                            "remember_me=" + result.getCookieValue(),
                            (int) maxAge));
            return true;
        }
        return false;
    }

    private boolean hasRememberCookie(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return false;
        }
        for (Cookie cookie : cookies) {
            if ("remember_me".equals(cookie.getName())) {
                return true;
            }
        }
        return false;
    }

    private void rotateRememberCookie(HttpServletRequest request,
                                      HttpServletResponse response) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return;
        }
        for (Cookie cookie : cookies) {
            if (!"remember_me".equals(cookie.getName())) {
                continue;
            }
            RememberMeService.AuthResult result =
                    rememberMeService.authenticate(cookie.getValue());
            if (result == null) {
                response.addHeader("Set-Cookie", CookieUtil.delete(request));
                return;
            }
            long maxAge = Math.max(0,
                    (result.getExpiresAt().getTime()
                            - System.currentTimeMillis()) / 1000);
            response.addHeader("Set-Cookie",
                    CookieUtil.build(request,
                            "remember_me=" + result.getCookieValue(),
                            (int) maxAge));
            return;
        }
    }

    private String encode(String value) throws UnsupportedEncodingException {
        return URLEncoder.encode(value, "UTF-8");
    }
}

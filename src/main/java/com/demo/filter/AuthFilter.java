package com.demo.filter;

import com.demo.util.ReturnUrls;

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

        if (isWhitelisted(path) || isAuthenticated(httpRequest)) {
            chain.doFilter(request, response);
            return;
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

    private String encode(String value) throws UnsupportedEncodingException {
        return URLEncoder.encode(value, "UTF-8");
    }
}

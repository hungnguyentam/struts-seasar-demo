package com.demo.util;

import javax.servlet.http.HttpServletRequest;

public final class ReturnUrls {

    private ReturnUrls() {
    }

    public static boolean isSafe(String returnUrl) {
        if (returnUrl == null || returnUrl.isEmpty()) {
            return false;
        }
        if (!returnUrl.startsWith("/")) {
            return false;
        }
        if (returnUrl.startsWith("//") || returnUrl.indexOf('\\') >= 0) {
            return false;
        }
        for (int i = 0; i < returnUrl.length(); i++) {
            char ch = returnUrl.charAt(i);
            if (ch == '\r' || ch == '\n' || Character.isISOControl(ch)) {
                return false;
            }
        }
        if (returnUrl.indexOf('%') >= 0
                || returnUrl.indexOf('{') >= 0
                || returnUrl.indexOf('}') >= 0
                || returnUrl.indexOf('$') >= 0
                || returnUrl.indexOf('#') >= 0) {
            return false;
        }
        return true;
    }

    public static String build(HttpServletRequest request) {
        String contextPath = request.getContextPath();
        String requestUri = request.getRequestURI();

        if (requestUri == null) {
            return "/";
        }
        if (contextPath != null && !contextPath.isEmpty()
                && requestUri.startsWith(contextPath)) {
            requestUri = requestUri.substring(contextPath.length());
        }
        if (requestUri.isEmpty()) {
            requestUri = "/";
        }

        String queryString = request.getQueryString();
        if (queryString != null && !queryString.isEmpty()) {
            return requestUri + "?" + queryString;
        }
        return requestUri;
    }
}

package com.demo.util;

import javax.servlet.http.HttpServletRequest;

public final class CookieUtil {

    private CookieUtil() {
    }

    public static String build(HttpServletRequest request,
                               String cookieValue,
                               int maxAge) {
        StringBuilder header = new StringBuilder(cookieValue);
        header.append("; Path=");
        header.append(cookiePath(request));
        header.append("; Max-Age=");
        header.append(maxAge);
        header.append("; HttpOnly");
        if (request.isSecure()) {
            header.append("; Secure");
        }
        header.append("; SameSite=Lax");
        return header.toString();
    }

    public static String delete(HttpServletRequest request) {
        StringBuilder header = new StringBuilder("remember_me=");
        header.append("; Path=");
        header.append(cookiePath(request));
        header.append("; Max-Age=0");
        header.append("; HttpOnly");
        if (request.isSecure()) {
            header.append("; Secure");
        }
        header.append("; SameSite=Lax");
        return header.toString();
    }

    private static String cookiePath(HttpServletRequest request) {
        String contextPath = request.getContextPath();
        return contextPath == null || contextPath.isEmpty()
                ? "/" : contextPath;
    }
}

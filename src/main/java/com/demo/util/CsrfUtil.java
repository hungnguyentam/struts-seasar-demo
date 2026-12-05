package com.demo.util;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

public final class CsrfUtil {

    public static final String SESSION_KEY = "csrfToken";
    public static final String PARAMETER_NAME = "csrfToken";

    private static final SecureRandom RANDOM = new SecureRandom();

    private CsrfUtil() {
    }

    public static String issue(HttpSession session) {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(bytes);
        session.setAttribute(SESSION_KEY, token);
        return token;
    }

    public static boolean isValid(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return false;
        }
        Object sessionToken = session.getAttribute(SESSION_KEY);
        String submittedToken = request.getParameter(PARAMETER_NAME);
        if (!(sessionToken instanceof String) || submittedToken == null) {
            return false;
        }
        byte[] expected = ((String) sessionToken)
                .getBytes(StandardCharsets.UTF_8);
        byte[] submitted = submittedToken.getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(expected, submitted);
    }
}

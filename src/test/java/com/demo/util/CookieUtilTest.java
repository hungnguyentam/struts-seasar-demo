package com.demo.util;

import org.junit.Test;

import javax.servlet.http.HttpServletRequest;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class CookieUtilTest {

    @Test
    public void build_shouldIncludeHttpOnlyPathMaxAgeAndSecureWhenHttps() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getContextPath()).thenReturn("/demo");
        when(request.isSecure()).thenReturn(true);

        String header = CookieUtil.build(request, "remember_me=token", 1209600);

        assertEquals("remember_me=token; Path=/demo; Max-Age=1209600; HttpOnly; Secure; SameSite=Lax",
                header);
    }

    @Test
    public void build_shouldUseRootPathAndNoSecureWhenHttp() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getContextPath()).thenReturn("");
        when(request.isSecure()).thenReturn(false);

        String header = CookieUtil.build(request, "remember_me=token", 0);

        assertEquals("remember_me=token; Path=/; Max-Age=0; HttpOnly; SameSite=Lax", header);
    }

    @Test
    public void delete_shouldUseMaxAgeZeroAndHttpOnly() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getContextPath()).thenReturn("/demo");
        when(request.isSecure()).thenReturn(false);

        String header = CookieUtil.delete(request);

        assertEquals("remember_me=; Path=/demo; Max-Age=0; HttpOnly; SameSite=Lax", header);
    }
}

package com.demo.util;

import org.junit.Test;

import javax.servlet.http.HttpServletRequest;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class ReturnUrlsTest {

    @Test
    public void isSafe_shouldAcceptLocalPaths() {
        assertTrue(ReturnUrls.isSafe("/welcome"));
        assertTrue(ReturnUrls.isSafe("/hello?x=1"));
    }

    @Test
    public void isSafe_shouldRejectUnsafeValues() {
        assertFalse(ReturnUrls.isSafe(null));
        assertFalse(ReturnUrls.isSafe(""));
        assertFalse(ReturnUrls.isSafe("//evil.com"));
        assertFalse(ReturnUrls.isSafe("/\\evil.com"));
        assertFalse(ReturnUrls.isSafe("http://evil.com"));
        assertFalse(ReturnUrls.isSafe("welcome"));
        assertFalse(ReturnUrls.isSafe("/welcome\nnext"));
        assertFalse(ReturnUrls.isSafe("/%{script}"));
        assertFalse(ReturnUrls.isSafe("/$%7Bscript%7D"));
    }

    @Test
    public void build_shouldIncludeContextRelativePathAndQueryString() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getContextPath()).thenReturn("/demo");
        when(request.getRequestURI()).thenReturn("/demo/users");
        when(request.getQueryString()).thenReturn("page=2");

        assertEquals("/users?page=2", ReturnUrls.build(request));
    }

    @Test
    public void build_shouldOmitMissingQueryString() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getContextPath()).thenReturn("");
        when(request.getRequestURI()).thenReturn("/hello");
        when(request.getQueryString()).thenReturn(null);

        assertEquals("/hello", ReturnUrls.build(request));
    }
}

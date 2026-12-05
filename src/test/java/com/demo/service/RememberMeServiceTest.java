package com.demo.service;

import com.demo.dao.RememberTokenDao;
import com.demo.model.RememberToken;
import org.junit.Test;

import java.util.Calendar;
import java.util.Date;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class RememberMeServiceTest {

    @Test
    public void issue_shouldReturnSelectorAndValidatorAndStoreHash() {
        RememberTokenDao dao = mock(RememberTokenDao.class);
        RememberMeService service = new RememberMeService(dao);

        String cookieValue = service.issue(42);

        assertNotNull(cookieValue);
        String[] parts = cookieValue.split(":", 2);
        assertEquals(2, parts.length);
        verify(dao).insert(any(RememberToken.class));
        assertEquals(43, parts[0].length());
        assertEquals(43, parts[1].length());
    }

    @Test
    public void authenticate_shouldReturnUserAndRotatedCookieForValidToken() {
        RememberTokenDao dao = mock(RememberTokenDao.class);
        RememberToken token = new RememberToken();
        token.setUserId(42);
        token.setSelector("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa");
        token.setValidatorHash(rememberMeHash("bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb"));
        token.setExpiresAt(new Date(System.currentTimeMillis() + 86400000));
        when(dao.findBySelector(token.getSelector())).thenReturn(token);

        RememberMeService service = new RememberMeService(dao);
        RememberMeService.AuthResult result =
                service.authenticate(token.getSelector() + ":bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb");

        assertNotNull(result);
        assertEquals(42, result.getUserId());
        assertNotNull(result.getCookieValue());
        verify(dao).updateValidatorHash(eq(token.getSelector()),
                org.mockito.ArgumentMatchers.anyString());
    }

    @Test
    public void authenticate_shouldRejectMalformedInvalidAndExpiredTokens() {
        RememberTokenDao dao = mock(RememberTokenDao.class);
        RememberMeService service = new RememberMeService(dao);

        assertNull(service.authenticate("invalid"));

        RememberToken expired = new RememberToken();
        expired.setSelector("expired");
        expired.setValidatorHash(rememberMeHash("validator"));
        expired.setExpiresAt(new Date(System.currentTimeMillis() - 1000));
        when(dao.findBySelector("expired")).thenReturn(expired);
        assertNull(service.authenticate("expired:validator"));

        RememberToken wrong = new RememberToken();
        wrong.setSelector("wrong");
        wrong.setValidatorHash(rememberMeHash("right"));
        wrong.setExpiresAt(new Date(System.currentTimeMillis() + 86400000));
        when(dao.findBySelector("wrong")).thenReturn(wrong);
        assertNull(service.authenticate("wrong:wrong"));
    }

    @Test
    public void revoke_shouldDeleteSelector() {
        RememberTokenDao dao = mock(RememberTokenDao.class);
        RememberMeService service = new RememberMeService(dao);

        service.revoke("selector:validator");

        verify(dao).deleteBySelector("selector");
    }

    @Test
    public void revokeAllForUser_shouldDeleteAllUserTokens() {
        RememberTokenDao dao = mock(RememberTokenDao.class);
        RememberMeService service = new RememberMeService(dao);

        service.revokeAllForUser(42);

        verify(dao).deleteByUserId(42);
    }

    private String rememberMeHash(String value) {
        try {
            java.security.MessageDigest digest =
                    java.security.MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(value.getBytes("UTF-8"));
            StringBuilder hex = new StringBuilder();
            for (byte b : bytes) {
                hex.append(String.format("%02x", b & 0xff));
            }
            return hex.toString();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}

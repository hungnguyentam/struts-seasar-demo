package com.demo.service;

import com.demo.dao.UserDao;
import com.demo.model.User;
import com.demo.util.PasswordUtil;
import org.junit.Before;
import org.junit.Test;

import javax.servlet.http.HttpSession;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AuthServiceTest {

    private UserDao userDao;
    private AuthService authService;

    @Before
    public void setUp() {
        userDao = mock(UserDao.class);
        authService = new AuthService(userDao);
    }

    @Test
    public void register_missingFields_returnsError() {
        String res = authService.register("", "e@x.com", "password123", "password123");
        assertNotNull(res);
    }

    @Test
    public void register_passwordMismatch_returnsError() {
        String res = authService.register("alice", "e@x.com", "pass1", "pass2");
        assertEquals("Password and confirmation must match.", res);
    }

    @Test
    public void register_shortUsername_returnsError() {
        String res = authService.register("ab", "e@x.com", "password123", "password123");
        assertEquals("Username must be at least 3 characters.", res);
    }

    @Test
    public void register_shortPassword_returnsError() {
        String res = authService.register("alice", "e@x.com", "short", "short");
        assertEquals("Password must be at least 8 characters.", res);
    }

    @Test
    public void register_usernameAlreadyExists_returnsError() {
        when(userDao.existsByUsername("alice")).thenReturn(true);
        String res = authService.register("alice", "e@x.com", "password123", "password123");
        assertEquals("This username is already in use.", res);
    }

    @Test
    public void register_emailAlreadyExists_returnsError() {
        when(userDao.existsByUsername("alice")).thenReturn(false);
        when(userDao.existsByEmail("e@x.com")).thenReturn(true);
        String res = authService.register("alice", "e@x.com", "password123", "password123");
        assertEquals("This email address is already in use.", res);
    }

    @Test
    public void register_success_insertsUserAndReturnsNull() {
        when(userDao.existsByUsername("alice")).thenReturn(false);
        when(userDao.existsByEmail("e@x.com")).thenReturn(false);

        String res = authService.register(" alice ", "E@X.COM", "password123", "password123");
        assertNull(res);
        verify(userDao, times(1)).insert(any(User.class));
    }

    @Test
    public void login_blankInputs_returnsNull() {
        assertNull(authService.login("", "password"));
        assertNull(authService.login("user", ""));
    }

    @Test
    public void login_userNotFound_returnsNull() {
        when(userDao.findByUsername("bob")).thenReturn(null);
        assertNull(authService.login("bob", "password123"));
    }

    @Test
    public void login_wrongPassword_returnsNull() {
        User u = new User();
        u.setUsername("bob");
        u.setPasswordHash(PasswordUtil.createHash("right-password"));
        when(userDao.findByUsername("bob")).thenReturn(u);

        assertNull(authService.login("bob", "wrong-password"));
    }

    @Test
    public void login_success_returnsUser() {
        User u = new User();
        u.setUsername("bob");
        u.setPasswordHash(PasswordUtil.createHash("secret"));
        when(userDao.findByUsername("bob")).thenReturn(u);

        User out = authService.login("bob", "secret");
        assertNotNull(out);
        assertEquals("bob", out.getUsername());
    }

    @Test
    public void logout_invalidatesSession() {
        HttpSession session = mock(HttpSession.class);
        authService.logout(session);
        verify(session).invalidate();
    }
}

package com.demo.service;

import com.demo.dao.UserDao;
import com.demo.model.User;
import com.demo.util.PasswordUtil;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import javax.servlet.http.HttpSession;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AuthServiceTest {

    @Test
    public void register_shouldRejectMissingFields() {
        UserDao userDao = mock(UserDao.class);
        AuthService authService = new AuthService(userDao);

        String result = authService.register("", "user@example.com", "Password123", "Password123");

        assertEquals("All fields are required.", result);
        verifyNoInteractions(userDao);
    }

    @Test
    public void register_shouldRejectMismatchedPasswords() {
        UserDao userDao = mock(UserDao.class);
        AuthService authService = new AuthService(userDao);

        String result = authService.register("alice", "alice@example.com", "Password123", "Password124");

        assertEquals("Password and confirmation must match.", result);
        verifyNoInteractions(userDao);
    }

    @Test
    public void register_shouldRejectDuplicateUsername() {
        UserDao userDao = mock(UserDao.class);
        when(userDao.existsByUsername("alice")).thenReturn(true);
        AuthService authService = new AuthService(userDao);

        String result = authService.register("alice", "alice@example.com", "Password123", "Password123");

        assertEquals("This username is already in use.", result);
        verify(userDao).existsByUsername("alice");
        verify(userDao, never()).existsByEmail(anyString());
    }

    @Test
    public void register_shouldCreateUserWithTrimmedAndLowercasedValues() {
        UserDao userDao = mock(UserDao.class);
        when(userDao.existsByUsername("alice")).thenReturn(false);
        when(userDao.existsByEmail("alice@example.com")).thenReturn(false);
        AuthService authService = new AuthService(userDao);

        String result = authService.register("  Alice  ", "  Alice@Example.com  ", "Password123", "Password123");

        assertNull(result);
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userDao).insert(userCaptor.capture());

        User savedUser = userCaptor.getValue();
        assertEquals("Alice", savedUser.getUsername());
        assertEquals("alice@example.com", savedUser.getEmail());
        assertEquals("USER", savedUser.getRole());
        assertEquals("ACTIVE", savedUser.getStatus());
        assertNotNull(savedUser.getPasswordHash());
        assertNotNull(savedUser.getCreatedAt());
        assertNotNull(savedUser.getUpdatedAt());
        assertTrue(PasswordUtil.verifyPassword("Password123", savedUser.getPasswordHash()));
    }

    @Test
    public void login_shouldReturnUserWhenCredentialsAreValid() {
        UserDao userDao = mock(UserDao.class);
        User storedUser = new User();
        storedUser.setUsername("alice");
        storedUser.setEmail("alice@example.com");
        storedUser.setPasswordHash(PasswordUtil.createHash("Password123"));
        when(userDao.findByUsername("alice")).thenReturn(storedUser);
        AuthService authService = new AuthService(userDao);

        User result = authService.login("alice", "Password123");

        assertSame(storedUser, result);
    }

    @Test
    public void login_shouldReturnNullForBlankInputOrBadPassword() {
        UserDao userDao = mock(UserDao.class);
        User storedUser = new User();
        storedUser.setPasswordHash(PasswordUtil.createHash("Password123"));
        when(userDao.findByEmail("alice@example.com")).thenReturn(storedUser);
        AuthService authService = new AuthService(userDao);

        assertNull(authService.login("", "Password123"));
        assertNull(authService.login("alice@example.com", "WrongPassword"));
        assertNull(authService.login("alice@example.com", ""));
    }

    @Test
    public void logout_shouldInvalidateSessionWhenPresent() {
        UserDao userDao = mock(UserDao.class);
        HttpSession session = mock(HttpSession.class);
        AuthService authService = new AuthService(userDao);

        authService.logout(session);

        verify(session).invalidate();
    }

    @Test
    public void logout_shouldIgnoreNullSession() {
        UserDao userDao = mock(UserDao.class);
        AuthService authService = new AuthService(userDao);

        authService.logout(null);

        // no exception expected
    }

    @Test
    public void ensureInitialAdmin_shouldDoNothingWhenAdminExists() {
        UserDao userDao = mock(UserDao.class);
        when(userDao.existsByRole("ADMIN")).thenReturn(true);
        AuthService authService = new AuthService(userDao);

        assertNull(authService.ensureInitialAdmin("secret"));
        verify(userDao, never()).findByUsername("admin");
    }

    @Test
    public void ensureInitialAdmin_shouldPromoteExistingAdminUsername() {
        UserDao userDao = mock(UserDao.class);
        when(userDao.existsByRole("ADMIN")).thenReturn(false);
        User admin = new User();
        admin.setUsername("admin");
        admin.setRole("USER");
        admin.setPasswordHash("existing-password-hash");
        when(userDao.findByUsername("admin")).thenReturn(admin);
        AuthService authService = new AuthService(userDao);

        assertNull(authService.ensureInitialAdmin("secret"));
        assertEquals("ADMIN", admin.getRole());
        assertEquals("existing-password-hash", admin.getPasswordHash());
        verify(userDao).update(admin);
    }

    @Test
    public void ensureInitialAdmin_shouldCreateAdminWithEnvironmentPassword() {
        UserDao userDao = mock(UserDao.class);
        when(userDao.existsByRole("ADMIN")).thenReturn(false);
        when(userDao.findByUsername("admin")).thenReturn(null);
        AuthService authService = new AuthService(userDao);

        assertNull(authService.ensureInitialAdmin("EnvironmentSecret123"));
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userDao).insert(captor.capture());

        User admin = captor.getValue();
        assertEquals("admin", admin.getUsername());
        assertEquals("admin@localhost", admin.getEmail());
        assertEquals("ADMIN", admin.getRole());
        assertEquals("ACTIVE", admin.getStatus());
        assertTrue(PasswordUtil.verifyPassword("EnvironmentSecret123", admin.getPasswordHash()));
    }

    @Test
    public void ensureInitialAdmin_shouldGenerateSixteenCharacterPassword() {
        UserDao userDao = mock(UserDao.class);
        when(userDao.existsByRole("ADMIN")).thenReturn(false);
        when(userDao.findByUsername("admin")).thenReturn(null);
        AuthService authService = new AuthService(userDao);

        String generated = authService.ensureInitialAdmin(null);

        assertNotNull(generated);
        assertEquals(16, generated.length());
        verify(userDao).insert(any(User.class));
    }
}

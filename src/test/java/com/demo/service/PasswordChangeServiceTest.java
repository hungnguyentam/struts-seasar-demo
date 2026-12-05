package com.demo.service;

import com.demo.dao.UserDao;
import com.demo.model.User;
import com.demo.util.PasswordUtil;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

public class PasswordChangeServiceTest {

    @Test
    public void changeOwnPassword_shouldRejectWrongCurrentPassword() {
        UserDao userDao = mock(UserDao.class);
        PasswordChangeService service = new PasswordChangeService(userDao);
        User user = new User();
        user.setPasswordHash(PasswordUtil.createHash("OldPassword123"));

        String error = service.changeOwnPassword(
                user, "WrongPassword123", "NewPassword123", "NewPassword123");

        assertEquals("Mật khẩu hiện tại không đúng.", error);
        verify(userDao, never()).update(user);
    }

    @Test
    public void changeOwnPassword_shouldUpdateHashForValidInput() {
        UserDao userDao = mock(UserDao.class);
        PasswordChangeService service = new PasswordChangeService(userDao);
        User user = new User();
        user.setPasswordHash(PasswordUtil.createHash("OldPassword123"));

        String error = service.changeOwnPassword(
                user, "OldPassword123", "NewPassword123", "NewPassword123");

        assertNull(error);
        assertNotNull(user.getPasswordHash());
        assertTrue(PasswordUtil.verifyPassword("NewPassword123", user.getPasswordHash()));
        verify(userDao).update(user);
    }

    @Test
    public void changeOwnPassword_shouldRejectShortOrMismatchedPassword() {
        UserDao userDao = mock(UserDao.class);
        PasswordChangeService service = new PasswordChangeService(userDao);
        User user = new User();
        user.setPasswordHash(PasswordUtil.createHash("OldPassword123"));

        assertEquals("Password must be at least 8 characters.",
                service.changeOwnPassword(user, "OldPassword123", "short", "short"));
        assertEquals("Password and confirmation must match.",
                service.changeOwnPassword(
                        user, "OldPassword123", "NewPassword123", "NewPassword124"));
        verify(userDao, never()).update(user);
    }

    @Test
    public void resetPassword_shouldUpdateAdminSelectedUserWithoutCurrentPassword() {
        UserDao userDao = mock(UserDao.class);
        PasswordChangeService service = new PasswordChangeService(userDao);
        User user = new User();

        String error = service.resetPassword(
                user, "AdminNewPassword123", "AdminNewPassword123");

        assertNull(error);
        assertTrue(PasswordUtil.verifyPassword(
                "AdminNewPassword123", user.getPasswordHash()));
        verify(userDao).update(user);
    }

    @Test
    public void resetPassword_shouldRejectShortOrMismatchedPassword() {
        UserDao userDao = mock(UserDao.class);
        PasswordChangeService service = new PasswordChangeService(userDao);
        User user = new User();

        assertEquals("Password must be at least 8 characters.",
                service.resetPassword(user, "short", "short"));
        assertEquals("Password and confirmation must match.",
                service.resetPassword(
                        user, "AdminNewPassword123", "AdminNewPassword124"));
        verify(userDao, never()).update(user);
    }
}

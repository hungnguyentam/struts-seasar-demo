package com.demo.action;

import com.demo.dao.UserDao;
import com.demo.model.User;
import com.demo.service.PasswordChangeService;
import com.demo.service.RememberMeService;
import com.demo.util.CsrfUtil;
import org.junit.Before;
import org.junit.Test;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class ResetPasswordActionTest {

    private UserDao userDao;
    private PasswordChangeService passwordChangeService;
    private ResetPasswordAction action;
    private RememberMeService rememberMeService;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;

    @Before
    public void setUp() {
        userDao = mock(UserDao.class);
        passwordChangeService = mock(PasswordChangeService.class);
        rememberMeService = mock(RememberMeService.class);
        action = new ResetPasswordAction(
                userDao, passwordChangeService, rememberMeService);
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        action.setServletRequest(request);
        action.setServletResponse(response);
        when(request.getMethod()).thenReturn("POST");
        when(request.getSession(false)).thenReturn(session);
        when(request.getParameter("csrfToken")).thenReturn("valid-token");
        when(session.getAttribute(CsrfUtil.SESSION_KEY)).thenReturn("valid-token");
        User admin = new User();
        admin.setRole("ADMIN");
        when(session.getAttribute("currentUser")).thenReturn(admin);
    }

    @Test
    public void execute_shouldRejectMissingCsrfToken() {
        when(request.getParameter("csrfToken")).thenReturn(null);

        assertEquals("forbidden", action.execute());
        verify(response).setStatus(403);
    }

    @Test
    public void execute_shouldRejectMissingTargetUser() {
        action.setUserId(42);
        action.setNewPassword("NewPassword123");
        action.setConfirmPassword("NewPassword123");
        when(userDao.findById(42)).thenReturn(null);

        assertEquals("success", action.execute());
        assertEquals("Người dùng không tồn tại.", action.getMessage());
        verify(session).setAttribute("flashMessage",
                "Người dùng không tồn tại.");
        verify(passwordChangeService, never()).resetPassword(
                org.mockito.ArgumentMatchers.any(User.class),
                org.mockito.ArgumentMatchers.anyString(),
                org.mockito.ArgumentMatchers.anyString());
    }

    @Test
    public void execute_shouldResetTargetUserPassword() {
        User target = new User();
        target.setId(42);
        target.setRole("USER");
        when(userDao.findById(42)).thenReturn(target);
        when(passwordChangeService.resetPassword(
                target, "NewPassword123", "NewPassword123")).thenReturn(null);
        action.setUserId(42);
        action.setNewPassword("NewPassword123");
        action.setConfirmPassword("NewPassword123");

        assertEquals("success", action.execute());
        assertEquals("Đã đổi mật khẩu cho người dùng.", action.getMessage());
        verify(rememberMeService).revokeAllForUser(42);
    }

    @Test
    public void execute_shouldKeepTargetUserIdentityAndReturnInputOnError() {
        User target = new User();
        target.setId(42);
        target.setUsername("alice");
        target.setRole("USER");
        when(userDao.findById(42)).thenReturn(target);
        when(passwordChangeService.resetPassword(
                target, "short", "short"))
                .thenReturn("Password must be at least 8 characters.");
        action.setUserId(42);
        action.setNewPassword("short");
        action.setConfirmPassword("short");

        assertEquals("success", action.execute());
        assertEquals("Password must be at least 8 characters.", action.getMessage());
        verify(session).setAttribute("flashMessage",
                "Password must be at least 8 characters.");
        assertEquals("alice", target.getUsername());
        assertEquals("USER", target.getRole());
    }

    @Test
    public void execute_shouldRejectRegularUser() {
        User regular = new User();
        regular.setRole("USER");
        when(session.getAttribute("currentUser")).thenReturn(regular);

        assertEquals("forbidden", action.execute());
        verify(response).setStatus(403);
    }
}

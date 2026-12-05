package com.demo.action;

import com.demo.model.User;
import com.demo.dao.UserDao;
import com.demo.service.PasswordChangeService;
import com.demo.service.RememberMeService;
import com.demo.util.CsrfUtil;
import org.junit.Before;
import org.junit.Test;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class ChangePasswordActionTest {

    private PasswordChangeService passwordChangeService;
    private RememberMeService rememberMeService;
    private ChangePasswordAction action;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession oldSession;
    private HttpSession newSession;
    private User currentUser;
    private UserDao userDao;

    @Before
    public void setUp() {
        passwordChangeService = mock(PasswordChangeService.class);
        rememberMeService = mock(RememberMeService.class);
        userDao = mock(UserDao.class);
        action = new ChangePasswordAction(
                passwordChangeService, rememberMeService, userDao);
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        oldSession = mock(HttpSession.class);
        newSession = mock(HttpSession.class);
        currentUser = new User();
        currentUser.setId(42);
        when(userDao.findById(42)).thenReturn(currentUser);
        action.setServletRequest(request);
        action.setServletResponse(response);
        when(request.getSession(false)).thenReturn(oldSession);
        when(request.getSession(true)).thenReturn(newSession);
        when(oldSession.getAttribute("currentUser")).thenReturn(currentUser);
    }

    @Test
    public void get_shouldIssueCsrfToken() {
        when(request.getMethod()).thenReturn("GET");

        assertEquals("input", action.execute());
        assertNotNull(action.getCsrfToken());
    }

    @Test
    public void post_shouldRejectMissingCsrfToken() {
        when(request.getMethod()).thenReturn("POST");
        when(request.getParameter("csrfToken")).thenReturn(null);

        assertEquals("forbidden", action.execute());
        verify(response).setStatus(403);
    }

    @Test
    public void post_shouldReturnInputAndRefreshTokenForServiceError() {
        when(request.getMethod()).thenReturn("POST");
        when(request.getParameter("csrfToken")).thenReturn("valid-token");
        when(oldSession.getAttribute(CsrfUtil.SESSION_KEY)).thenReturn("valid-token");
        when(passwordChangeService.changeOwnPassword(
                currentUser, "wrong", "NewPassword123", "NewPassword123"))
                .thenReturn("Mật khẩu hiện tại không đúng.");
        action.setCurrentPassword("wrong");
        action.setNewPassword("NewPassword123");
        action.setConfirmPassword("NewPassword123");

        assertEquals("input", action.execute());
        assertEquals("Mật khẩu hiện tại không đúng.", action.getMessage());
        assertNotNull(action.getCsrfToken());
    }

    @Test
    public void post_shouldInvalidateSessionAndRevokeRememberCookie() {
        when(request.getMethod()).thenReturn("POST");
        when(request.getParameter("csrfToken")).thenReturn("valid-token");
        when(oldSession.getAttribute(CsrfUtil.SESSION_KEY)).thenReturn("valid-token");
        when(passwordChangeService.changeOwnPassword(
                currentUser, "OldPassword123", "NewPassword123", "NewPassword123"))
                .thenReturn(null);
        when(request.getCookies()).thenReturn(new Cookie[] {
                new Cookie("remember_me", "selector:validator")
        });
        action.setCurrentPassword("OldPassword123");
        action.setNewPassword("NewPassword123");
        action.setConfirmPassword("NewPassword123");

        assertEquals("success", action.execute());
        verify(oldSession).invalidate();
        verify(rememberMeService).revokeAllForUser(currentUser.getId());
        verify(rememberMeService).revoke("selector:validator");
        verify(response).addHeader(org.mockito.ArgumentMatchers.eq("Set-Cookie"),
                org.mockito.ArgumentMatchers.contains("Max-Age=0"));
        assertEquals("/login", action.getRedirectTarget());
    }

    @Test
    public void post_shouldRedirectLoginWithoutRememberCookie() {
        when(request.getMethod()).thenReturn("POST");
        when(request.getParameter("csrfToken")).thenReturn("valid-token");
        when(oldSession.getAttribute(CsrfUtil.SESSION_KEY)).thenReturn("valid-token");
        when(passwordChangeService.changeOwnPassword(
                currentUser, "OldPassword123", "NewPassword123", "NewPassword123"))
                .thenReturn(null);
        action.setCurrentPassword("OldPassword123");
        action.setNewPassword("NewPassword123");
        action.setConfirmPassword("NewPassword123");

        assertEquals("success", action.execute());
        verify(oldSession).invalidate();
        assertEquals("/login", action.getRedirectTarget());
    }

    @Test
    public void post_shouldVerifyAgainstLatestDatabaseUser() {
        when(request.getMethod()).thenReturn("POST");
        when(request.getParameter("csrfToken")).thenReturn("valid-token");
        when(oldSession.getAttribute(CsrfUtil.SESSION_KEY)).thenReturn("valid-token");
        User latestUser = new User();
        latestUser.setId(42);
        when(userDao.findById(42)).thenReturn(latestUser);
        when(passwordChangeService.changeOwnPassword(
                latestUser, "OldPassword123", "NewPassword123", "NewPassword123"))
                .thenReturn(null);
        action.setCurrentPassword("OldPassword123");
        action.setNewPassword("NewPassword123");
        action.setConfirmPassword("NewPassword123");

        assertEquals("success", action.execute());
        verify(passwordChangeService).changeOwnPassword(
                latestUser, "OldPassword123", "NewPassword123", "NewPassword123");
    }
}

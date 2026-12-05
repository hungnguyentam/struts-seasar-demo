package com.demo.action;

import com.demo.service.AuthService;
import org.junit.Test;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class RegisterActionTest {

    @Test
    public void execute_shouldSetFlashAndReturnSuccess() {
        AuthService authService = mock(AuthService.class);
        when(authService.register("alice", "alice@example.com",
                "Password123", "Password123")).thenReturn(null);
        RegisterAction action = new RegisterAction(authService);
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpSession session = mock(HttpSession.class);
        when(request.getSession(true)).thenReturn(session);
        action.setServletRequest(request);
        action.setUsername("alice");
        action.setEmail("alice@example.com");
        action.setPassword("Password123");
        action.setConfirmPassword("Password123");

        assertEquals("success", action.execute());
        verify(session).setAttribute("flashMessage",
                "Đăng ký thành công.");
    }

    @Test
    public void execute_shouldKeepInputOnError() {
        AuthService authService = mock(AuthService.class);
        when(authService.register("alice", "alice@example.com",
                "Password123", "Password124"))
                .thenReturn("Password and confirmation must match.");
        RegisterAction action = new RegisterAction(authService);
        action.setUsername("alice");
        action.setEmail("alice@example.com");
        action.setPassword("Password123");
        action.setConfirmPassword("Password124");

        assertEquals("input", action.execute());
        assertEquals("Password and confirmation must match.", action.getMessage());
    }
}

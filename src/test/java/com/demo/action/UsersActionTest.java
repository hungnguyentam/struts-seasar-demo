package com.demo.action;

import com.demo.model.User;
import com.demo.service.AuthService;
import org.junit.Test;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class UsersActionTest {

    @Test
    public void execute_shouldReadAndRemoveFlashMessage() {
        AuthService authService = mock(AuthService.class);
        when(authService.getAllUsers()).thenReturn(Collections.<User>emptyList());
        UsersAction action = new UsersAction(authService);
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpSession session = mock(HttpSession.class);
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("flashMessage"))
                .thenReturn("Đăng ký thành công.");
        action.setServletRequest(request);

        assertEquals("success", action.execute());
        assertEquals("Đăng ký thành công.", action.getFlashMessage());
        verify(session).removeAttribute("flashMessage");
    }
}

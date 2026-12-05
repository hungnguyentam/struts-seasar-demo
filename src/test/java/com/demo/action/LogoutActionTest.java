package com.demo.action;

import org.junit.Test;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class LogoutActionTest {

    @Test
    public void execute_shouldInvalidateExistingSession() {
        LogoutAction action = new LogoutAction();
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpSession session = mock(HttpSession.class);
        when(request.getSession(false)).thenReturn(session);
        action.setServletRequest(request);

        assertEquals("success", action.execute());
        verify(session).invalidate();
    }

    @Test
    public void execute_shouldIgnoreMissingSession() {
        LogoutAction action = new LogoutAction();
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getSession(false)).thenReturn(null);
        action.setServletRequest(request);

        assertEquals("success", action.execute());
    }
}

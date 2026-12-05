package com.demo.interceptor;

import com.demo.model.User;
import com.opensymphony.xwork2.ActionContext;
import com.opensymphony.xwork2.ActionInvocation;
import org.junit.Test;

import javax.servlet.http.HttpServletResponse;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class AdminInterceptorTest {

    @Test
    public void intercept_shouldInvokeForAdmin() throws Exception {
        AdminInterceptor interceptor = new AdminInterceptor();
        Map<String, Object> session = new HashMap<>();
        User admin = new User();
        admin.setRole("ADMIN");
        session.put("currentUser", admin);

        ActionContext context = mock(ActionContext.class);
        when(context.getSession()).thenReturn(session);
        ActionInvocation invocation = mock(ActionInvocation.class);
        when(invocation.getInvocationContext()).thenReturn(context);
        when(invocation.invoke()).thenReturn("success");

        assertEquals("success", interceptor.intercept(invocation));
        verify(invocation).invoke();
    }

    @Test
    public void intercept_shouldReturnForbiddenForRegularUser() throws Exception {
        AdminInterceptor interceptor = new AdminInterceptor();
        HttpServletResponse response = mock(HttpServletResponse.class);
        interceptor.setServletResponse(response);

        Map<String, Object> session = new HashMap<>();
        User user = new User();
        user.setRole("USER");
        session.put("currentUser", user);

        ActionContext context = mock(ActionContext.class);
        when(context.getSession()).thenReturn(session);
        ActionInvocation invocation = mock(ActionInvocation.class);
        when(invocation.getInvocationContext()).thenReturn(context);

        assertEquals("forbidden", interceptor.intercept(invocation));
        verify(response).setStatus(HttpServletResponse.SC_FORBIDDEN);
    }

    @Test
    public void intercept_shouldReturnLoginWithoutUser() throws Exception {
        AdminInterceptor interceptor = new AdminInterceptor();
        ActionContext context = mock(ActionContext.class);
        when(context.getSession()).thenReturn(new HashMap<String, Object>());
        ActionInvocation invocation = mock(ActionInvocation.class);
        when(invocation.getInvocationContext()).thenReturn(context);

        assertEquals("login", interceptor.intercept(invocation));
    }
}

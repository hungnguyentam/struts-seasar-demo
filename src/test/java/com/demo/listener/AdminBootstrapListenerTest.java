package com.demo.listener;

import com.demo.service.AuthService;
import org.junit.Test;

import javax.servlet.ServletContextEvent;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class AdminBootstrapListenerTest {

    @Test
    public void contextInitialized_shouldRunInitialAdminBootstrap() {
        AuthService authService = mock(AuthService.class);
        when(authService.ensureInitialAdmin(System.getenv("APP_ADMIN_PASSWORD")))
                .thenReturn("generated-password");
        AdminBootstrapListener listener = new AdminBootstrapListener(authService);

        listener.contextInitialized(mock(ServletContextEvent.class));

        verify(authService).ensureInitialAdmin(System.getenv("APP_ADMIN_PASSWORD"));
    }
}

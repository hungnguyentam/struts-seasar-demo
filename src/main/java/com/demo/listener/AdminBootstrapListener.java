package com.demo.listener;

import com.demo.service.AuthService;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import java.util.logging.Level;
import java.util.logging.Logger;

public class AdminBootstrapListener implements ServletContextListener {

    private static final Logger LOGGER =
            Logger.getLogger(AdminBootstrapListener.class.getName());

    private final AuthService authService;

    public AdminBootstrapListener() {
        this(new AuthService());
    }

    AdminBootstrapListener(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public void contextInitialized(ServletContextEvent event) {
        String generatedPassword = authService.ensureInitialAdmin(
                System.getenv("APP_ADMIN_PASSWORD"));
        if (generatedPassword != null) {
            LOGGER.log(Level.WARNING,
                    "Initial admin password generated: {0}. Change this password immediately.",
                    generatedPassword);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
    }
}

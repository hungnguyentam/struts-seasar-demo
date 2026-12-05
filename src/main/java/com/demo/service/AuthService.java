package com.demo.service;

import com.demo.dao.UserDao;
import com.demo.model.User;
import com.demo.util.PasswordUtil;

import javax.servlet.http.HttpSession;
import java.security.SecureRandom;
import java.util.Date;
import java.util.List;

public class AuthService {

    private final UserDao userDao;

    public AuthService() {
        this.userDao = new UserDao();
    }

    // Package-visible constructor for tests to inject a mock UserDao
    AuthService(UserDao userDao) {
        this.userDao = userDao;
    }

    public String register(String username, String email, String password, String confirmPassword) {
        if (isBlank(username) || isBlank(email) || isBlank(password) || isBlank(confirmPassword)) {
            return "All fields are required.";
        }
        if (!password.equals(confirmPassword)) {
            return "Password and confirmation must match.";
        }
        if (username.trim().length() < 3) {
            return "Username must be at least 3 characters.";
        }
        if (password.length() < 8) {
            return "Password must be at least 8 characters.";
        }
        if (userDao.existsByUsername(username)) {
            return "This username is already in use.";
        }
        if (userDao.existsByEmail(email)) {
            return "This email address is already in use.";
        }

        User user = new User();
        user.setUsername(username.trim());
        user.setEmail(email.trim().toLowerCase());
        user.setPasswordHash(PasswordUtil.createHash(password));
        user.setStatus("ACTIVE");
        user.setRole("USER");
        Date now = new Date();
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        userDao.insert(user);
        return null;
    }

    public User login(String usernameOrEmail, String password) {
        if (isBlank(usernameOrEmail) || isBlank(password)) {
            return null;
        }

        User user = usernameOrEmail.contains("@") ? userDao.findByEmail(usernameOrEmail) : userDao.findByUsername(usernameOrEmail);
        if (user == null) {
            return null;
        }
        if (!PasswordUtil.verifyPassword(password, user.getPasswordHash())) {
            return null;
        }
        return user;
    }

    public List<User> getAllUsers() {
        return userDao.findAll();
    }

    public void logout(HttpSession session) {
        if (session != null) {
            session.invalidate();
        }
    }

    public String ensureInitialAdmin(String envPassword) {
        if (userDao.existsByRole("ADMIN")) {
            return null;
        }

        User admin = userDao.findByUsername("admin");
        if (admin != null) {
            admin.setRole("ADMIN");
            admin.setUpdatedAt(new Date());
            userDao.update(admin);
            return null;
        }

        String plainPassword;
        if (envPassword != null && !envPassword.trim().isEmpty()) {
            plainPassword = envPassword;
        } else {
            plainPassword = generatePassword();
        }

        User newAdmin = new User();
        newAdmin.setUsername("admin");
        newAdmin.setEmail("admin@localhost");
        newAdmin.setPasswordHash(PasswordUtil.createHash(plainPassword));
        newAdmin.setStatus("ACTIVE");
        newAdmin.setRole("ADMIN");
        Date now = new Date();
        newAdmin.setCreatedAt(now);
        newAdmin.setUpdatedAt(now);
        userDao.insert(newAdmin);
        return envPassword != null && !envPassword.trim().isEmpty() ? null : plainPassword;
    }

    private String generatePassword() {
        String alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789";
        SecureRandom random = new SecureRandom();
        StringBuilder password = new StringBuilder(16);
        for (int i = 0; i < 16; i++) {
            password.append(alphabet.charAt(random.nextInt(alphabet.length())));
        }
        return password.toString();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}

package com.demo.service;

import com.demo.dao.UserDao;
import com.demo.model.User;
import com.demo.util.PasswordUtil;

import javax.servlet.http.HttpSession;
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

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}

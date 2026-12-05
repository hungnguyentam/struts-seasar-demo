package com.demo.service;

import com.demo.dao.UserDao;
import com.demo.model.User;
import com.demo.util.PasswordUtil;

import java.util.Date;

public class PasswordChangeService {

    private final UserDao userDao;

    public PasswordChangeService() {
        this(new UserDao());
    }

    PasswordChangeService(UserDao userDao) {
        this.userDao = userDao;
    }

    public String changeOwnPassword(User user, String currentPassword,
                                    String newPassword, String confirmPassword) {
        if (user == null || currentPassword == null
                || !PasswordUtil.verifyPassword(currentPassword, user.getPasswordHash())) {
            return "Mật khẩu hiện tại không đúng.";
        }

        String validationError = validateNewPassword(newPassword, confirmPassword);
        if (validationError != null) {
            return validationError;
        }

        user.setPasswordHash(PasswordUtil.createHash(newPassword));
        user.setUpdatedAt(new Date());
        userDao.update(user);
        return null;
    }

    public String resetPassword(User user, String newPassword, String confirmPassword) {
        if (user == null) {
            return "Người dùng không tồn tại.";
        }

        String validationError = validateNewPassword(newPassword, confirmPassword);
        if (validationError != null) {
            return validationError;
        }

        user.setPasswordHash(PasswordUtil.createHash(newPassword));
        user.setUpdatedAt(new Date());
        userDao.update(user);
        return null;
    }

    private String validateNewPassword(String newPassword, String confirmPassword) {
        if (newPassword == null || newPassword.length() < 8) {
            return "Password must be at least 8 characters.";
        }
        if (confirmPassword == null || !newPassword.equals(confirmPassword)) {
            return "Password and confirmation must match.";
        }
        return null;
    }
}

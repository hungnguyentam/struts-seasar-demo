package com.demo.action;

import com.demo.service.AuthService;
import com.opensymphony.xwork2.ActionSupport;

public class RegisterAction extends ActionSupport {

    private String username;
    private String email;
    private String password;
    private String confirmPassword;
    private String message;

    private final AuthService authService = new AuthService();

    @Override
    public String execute() {
        String error = authService.register(username, email, password, confirmPassword);
        if (error != null) {
            message = error;
            return INPUT;
        }
        message = "Đăng ký thành công. Vui lòng đăng nhập.";
        return SUCCESS;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }

    public String getMessage() {
        return message;
    }
}

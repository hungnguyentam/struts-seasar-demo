package com.demo.action;

import com.demo.service.AuthService;
import com.opensymphony.xwork2.ActionSupport;
import org.apache.struts2.interceptor.ServletRequestAware;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

public class RegisterAction extends ActionSupport implements ServletRequestAware {

    private String username;
    private String email;
    private String password;
    private String confirmPassword;
    private String message;

    private final AuthService authService;
    private HttpServletRequest request;

    public RegisterAction() {
        this(new AuthService());
    }

    RegisterAction(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public String execute() {
        String error = authService.register(username, email, password, confirmPassword);
        if (error != null) {
            message = error;
            return INPUT;
        }
        if (request != null) {
            HttpSession session = request.getSession(true);
            session.setAttribute("flashMessage", "Đăng ký thành công.");
        }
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

    @Override
    public void setServletRequest(HttpServletRequest request) {
        this.request = request;
    }
}

package com.demo.action;

import com.demo.model.User;
import com.demo.service.AuthService;
import com.opensymphony.xwork2.ActionSupport;
import org.apache.struts2.interceptor.SessionAware;

import java.util.Map;

public class LoginAction extends ActionSupport implements SessionAware {

    private String usernameOrEmail;
    private String password;
    private String message;
    private Map<String, Object> session;

    private final AuthService authService = new AuthService();

    @Override
    public String execute() {
        User user = authService.login(usernameOrEmail, password);
        if (user == null) {
            message = "Tên đăng nhập/email hoặc mật khẩu không đúng.";
            return INPUT;
        }
        session.put("currentUser", user);
        return SUCCESS;
    }

    public String getUsernameOrEmail() {
        return usernameOrEmail;
    }

    public void setUsernameOrEmail(String usernameOrEmail) {
        this.usernameOrEmail = usernameOrEmail;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public void setSession(Map<String, Object> session) {
        this.session = session;
    }
}

package com.demo.action;

import com.demo.service.AuthService;
import com.demo.util.CsrfUtil;
import com.opensymphony.xwork2.ActionSupport;
import org.apache.struts2.interceptor.ServletRequestAware;
import org.apache.struts2.interceptor.ServletResponseAware;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import javax.servlet.http.HttpServletResponse;

public class RegisterAction extends ActionSupport
        implements ServletRequestAware, ServletResponseAware {

    private String username;
    private String email;
    private String password;
    private String confirmPassword;
    private String message;

    private final AuthService authService;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private String csrfToken;

    public RegisterAction() {
        this(new AuthService());
    }

    RegisterAction(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public String execute() {
        if (request != null && "GET".equalsIgnoreCase(request.getMethod())) {
            HttpSession session = request.getSession(true);
            csrfToken = CsrfUtil.issue(session);
            return INPUT;
        }
        if (request != null && "POST".equalsIgnoreCase(request.getMethod())
                && !CsrfUtil.isValid(request)) {
            if (response != null) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            }
            return "forbidden";
        }
        String error = authService.register(username, email, password, confirmPassword);
        if (error != null) {
            if (request != null) {
                HttpSession session = request.getSession(true);
                csrfToken = CsrfUtil.issue(session);
            }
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

    public String getCsrfToken() {
        return csrfToken;
    }

    @Override
    public void setServletRequest(HttpServletRequest request) {
        this.request = request;
    }

    @Override
    public void setServletResponse(HttpServletResponse response) {
        this.response = response;
    }
}

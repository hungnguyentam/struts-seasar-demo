package com.demo.action;

import com.demo.model.User;
import com.demo.service.AuthService;
import com.demo.util.ReturnUrls;
import com.opensymphony.xwork2.ActionSupport;
import org.apache.struts2.interceptor.ServletRequestAware;
import org.apache.struts2.interceptor.ServletResponseAware;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class LoginAction extends ActionSupport
        implements ServletRequestAware, ServletResponseAware {

    private String usernameOrEmail;
    private String password;
    private String message;
    private String returnUrl;
    private String redirectTarget;
    private HttpServletRequest request;
    private HttpServletResponse response;

    private final AuthService authService;

    public LoginAction() {
        this(new AuthService());
    }

    LoginAction(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public String execute() {
        if (request != null && "GET".equalsIgnoreCase(request.getMethod())) {
            HttpSession existingSession = request.getSession(false);
            if (existingSession != null
                    && existingSession.getAttribute("currentUser") != null) {
                redirectTarget = "/";
                return SUCCESS;
            }
            message = null;
            return INPUT;
        }

        User user = authService.login(usernameOrEmail, password);
        if (user == null) {
            message = "Tên đăng nhập/email hoặc mật khẩu không đúng.";
            return INPUT;
        }

        if (request != null) {
            HttpSession oldSession = request.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }
            HttpSession newSession = request.getSession(true);
            newSession.setAttribute("currentUser", user);
        }

        redirectTarget = ReturnUrls.isSafe(returnUrl) ? returnUrl : "/";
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

    public String getReturnUrl() {
        return returnUrl;
    }

    public void setReturnUrl(String returnUrl) {
        this.returnUrl = returnUrl;
    }

    public String getRedirectTarget() {
        return redirectTarget;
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

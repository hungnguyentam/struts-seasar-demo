package com.demo.action;

import com.demo.model.User;
import com.demo.service.AuthService;
import com.demo.service.RememberMeService;
import com.demo.util.CookieUtil;
import com.demo.util.CsrfUtil;
import com.demo.util.ReturnUrls;
import com.opensymphony.xwork2.ActionSupport;
import org.apache.struts2.interceptor.ServletRequestAware;
import org.apache.struts2.interceptor.ServletResponseAware;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.servlet.http.Cookie;

public class LoginAction extends ActionSupport
        implements ServletRequestAware, ServletResponseAware {

    private String usernameOrEmail;
    private String password;
    private String message;
    private String returnUrl;
    private String redirectTarget;
    private boolean rememberMe;
    private String csrfToken;
    private HttpServletRequest request;
    private HttpServletResponse response;

    private final AuthService authService;
    private final RememberMeService rememberMeService;

    public LoginAction() {
        this(new AuthService(), new RememberMeService());
    }

    LoginAction(AuthService authService) {
        this(authService, new RememberMeService());
    }

    LoginAction(AuthService authService, RememberMeService rememberMeService) {
        this.authService = authService;
        this.rememberMeService = rememberMeService;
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
            HttpSession session = request.getSession(true);
            csrfToken = CsrfUtil.issue(session);
            message = null;
            return INPUT;
        }

        if (request != null && "POST".equalsIgnoreCase(request.getMethod())
                && !CsrfUtil.isValid(request)) {
            if (response != null) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            }
            return "forbidden";
        }

        User user = authService.login(usernameOrEmail, password);
        if (user == null) {
            if (request != null) {
                HttpSession session = request.getSession(true);
                csrfToken = CsrfUtil.issue(session);
            }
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
            CsrfUtil.issue(newSession);
            if (rememberMe) {
                String cookieValue = rememberMeService.issue(user.getId());
                String cookieHeader = CookieUtil.build(
                        request, "remember_me=" + cookieValue, 1209600);
                if (response != null) {
                    response.addHeader("Set-Cookie", cookieHeader);
                }
            } else {
                Cookie[] cookies = request.getCookies();
                if (cookies != null) {
                    for (Cookie cookie : cookies) {
                        if ("remember_me".equals(cookie.getName())) {
                            rememberMeService.revoke(cookie.getValue());
                            if (response != null) {
                                response.addHeader("Set-Cookie",
                                        CookieUtil.delete(request));
                            }
                            break;
                        }
                    }
                }
            }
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

    public boolean isRememberMe() {
        return rememberMe;
    }

    public String getCsrfToken() {
        return csrfToken;
    }

    public void setRememberMe(boolean rememberMe) {
        this.rememberMe = rememberMe;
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

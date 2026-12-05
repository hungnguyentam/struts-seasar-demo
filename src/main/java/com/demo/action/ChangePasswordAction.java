package com.demo.action;

import com.demo.model.User;
import com.demo.dao.UserDao;
import com.demo.service.PasswordChangeService;
import com.demo.service.RememberMeService;
import com.demo.util.CookieUtil;
import com.demo.util.CsrfUtil;
import com.opensymphony.xwork2.ActionSupport;
import org.apache.struts2.interceptor.ServletRequestAware;
import org.apache.struts2.interceptor.ServletResponseAware;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class ChangePasswordAction extends ActionSupport
        implements ServletRequestAware, ServletResponseAware {

    private String currentPassword;
    private String newPassword;
    private String confirmPassword;
    private String message;
    private String csrfToken;
    private String redirectTarget;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private final PasswordChangeService passwordChangeService;
    private final RememberMeService rememberMeService;
    private final UserDao userDao;

    public ChangePasswordAction() {
        this(new PasswordChangeService(), new RememberMeService(),
                new UserDao());
    }

    ChangePasswordAction(PasswordChangeService passwordChangeService,
                         RememberMeService rememberMeService) {
        this(passwordChangeService, rememberMeService, new UserDao());
    }

    ChangePasswordAction(PasswordChangeService passwordChangeService,
                         RememberMeService rememberMeService,
                         UserDao userDao) {
        this.passwordChangeService = passwordChangeService;
        this.rememberMeService = rememberMeService;
        this.userDao = userDao;
    }

    @Override
    public String execute() {
        if (request == null) {
            return "login";
        }

        HttpSession session = request.getSession(false);
        User currentUser = session == null
                ? null : (User) session.getAttribute("currentUser");

        if ("GET".equalsIgnoreCase(request.getMethod())) {
            if (currentUser == null) {
                return "login";
            }
            csrfToken = CsrfUtil.issue(request.getSession(true));
            return INPUT;
        }

        if (!"POST".equalsIgnoreCase(request.getMethod())) {
            if (response != null) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            }
            return "forbidden";
        }
        if (!CsrfUtil.isValid(request)) {
            if (response != null) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            }
            return "forbidden";
        }
        if (currentUser == null) {
            return "login";
        }

        User latestUser = currentUser.getId() > 0
                ? userDao.findById(currentUser.getId()) : null;
        if (latestUser == null) {
            return "login";
        }
        String error = passwordChangeService.changeOwnPassword(
                latestUser, currentPassword, newPassword, confirmPassword);
        if (error != null) {
            csrfToken = CsrfUtil.issue(request.getSession(true));
            message = error;
            return INPUT;
        }

        rememberMeService.revokeAllForUser(currentUser.getId());
        revokeRememberMe(request, response);
        session.invalidate();
        redirectTarget = "/login";
        return SUCCESS;
    }

    private void revokeRememberMe(HttpServletRequest request,
                                  HttpServletResponse response) {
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

    public String getCurrentPassword() {
        return currentPassword;
    }

    public void setCurrentPassword(String currentPassword) {
        this.currentPassword = currentPassword;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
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

package com.demo.action;

import com.demo.dao.UserDao;
import com.demo.model.User;
import com.demo.service.PasswordChangeService;
import com.demo.service.RememberMeService;
import com.demo.util.CsrfUtil;
import com.opensymphony.xwork2.ActionSupport;
import org.apache.struts2.interceptor.ServletRequestAware;
import org.apache.struts2.interceptor.ServletResponseAware;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class ResetPasswordAction extends ActionSupport
        implements ServletRequestAware, ServletResponseAware {

    private long userId;
    private String newPassword;
    private String confirmPassword;
    private String message;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private final UserDao userDao;
    private final PasswordChangeService passwordChangeService;
    private final RememberMeService rememberMeService;

    public ResetPasswordAction() {
        this(new UserDao(), new PasswordChangeService(),
                new RememberMeService());
    }

    ResetPasswordAction(UserDao userDao,
                        PasswordChangeService passwordChangeService) {
        this(userDao, passwordChangeService, new RememberMeService());
    }

    ResetPasswordAction(UserDao userDao,
                        PasswordChangeService passwordChangeService,
                        RememberMeService rememberMeService) {
        this.userDao = userDao;
        this.passwordChangeService = passwordChangeService;
        this.rememberMeService = rememberMeService;
    }

    @Override
    public String execute() {
        if (request == null) {
            return "login";
        }

        HttpSession session = request.getSession(false);
        Object currentUser = session == null
                ? null : session.getAttribute("currentUser");
        if (!(currentUser instanceof User)
                || !"ADMIN".equals(((User) currentUser).getRole())) {
            if (response != null) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            }
            return "forbidden";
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

        User target = userDao.findById(userId);
        if (target == null) {
            message = "Người dùng không tồn tại.";
            session.setAttribute("flashMessage", message);
            return SUCCESS;
        }

        String error = passwordChangeService.resetPassword(
                target, newPassword, confirmPassword);
        if (error != null) {
            message = error;
            session.setAttribute("flashMessage", message);
            return SUCCESS;
        }

        rememberMeService.revokeAllForUser(target.getId());
        session.setAttribute("flashMessage",
                "Đã đổi mật khẩu cho người dùng.");
        message = "Đã đổi mật khẩu cho người dùng.";
        return SUCCESS;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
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

    @Override
    public void setServletRequest(HttpServletRequest request) {
        this.request = request;
    }

    @Override
    public void setServletResponse(HttpServletResponse response) {
        this.response = response;
    }
}

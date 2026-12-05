package com.demo.action;

import com.demo.model.User;
import com.demo.service.AuthService;
import com.opensymphony.xwork2.ActionSupport;
import org.apache.struts2.interceptor.ServletRequestAware;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.List;

public class UsersAction extends ActionSupport implements ServletRequestAware {

    private final AuthService authService;
    private List<User> users;
    private String flashMessage;
    private HttpServletRequest request;

    public UsersAction() {
        this(new AuthService());
    }

    UsersAction(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public String execute() {
        users = authService.getAllUsers();
        if (request != null) {
            HttpSession session = request.getSession(false);
            if (session != null) {
                Object message = session.getAttribute("flashMessage");
                if (message != null) {
                    flashMessage = String.valueOf(message);
                    session.removeAttribute("flashMessage");
                }
            }
        }
        return SUCCESS;
    }

    public List<User> getUsers() {
        return users;
    }

    public String getFlashMessage() {
        return flashMessage;
    }

    @Override
    public void setServletRequest(HttpServletRequest request) {
        this.request = request;
    }
}

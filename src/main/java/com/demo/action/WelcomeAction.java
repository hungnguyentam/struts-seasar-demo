package com.demo.action;

import com.demo.model.User;
import com.opensymphony.xwork2.ActionSupport;
import org.apache.struts2.interceptor.SessionAware;

import java.util.Map;

public class WelcomeAction extends ActionSupport implements SessionAware {

    private Map<String, Object> session;
    private String username;

    @Override
    public String execute() {
        if (session == null) {
            return LOGIN;
        }
        User currentUser = (User) session.get("currentUser");
        if (currentUser == null) {
            return LOGIN;
        }
        username = currentUser.getUsername();
        return SUCCESS;
    }

    public String getUsername() {
        return username;
    }

    @Override
    public void setSession(Map<String, Object> session) {
        this.session = session;
    }
}

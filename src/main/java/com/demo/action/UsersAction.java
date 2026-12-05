package com.demo.action;

import com.demo.model.User;
import com.demo.service.AuthService;
import com.opensymphony.xwork2.ActionSupport;

import java.util.List;

public class UsersAction extends ActionSupport {

    private final AuthService authService = new AuthService();
    private List<User> users;

    @Override
    public String execute() {
        users = authService.getAllUsers();
        return SUCCESS;
    }

    public List<User> getUsers() {
        return users;
    }
}

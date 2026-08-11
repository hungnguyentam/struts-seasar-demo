package com.demo.action;

import com.demo.service.HelloService;

public class HelloAction {

    private String message;

    public String execute() {
        HelloService helloService = new HelloService();
        message = helloService.getMessage();
        return "success";
    }

    public String getMessage() {
        return message;
    }
}
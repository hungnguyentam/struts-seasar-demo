package com.demo.action;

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

public class LogoutAction extends ActionSupport
        implements ServletRequestAware, ServletResponseAware {

    private HttpServletRequest request;
    private HttpServletResponse response;
    private final RememberMeService rememberMeService;

    public LogoutAction() {
        this(new RememberMeService());
    }

    LogoutAction(RememberMeService rememberMeService) {
        this.rememberMeService = rememberMeService;
    }

    @Override
    public String execute() {
        if (request != null
                && !"POST".equalsIgnoreCase(request.getMethod())) {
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
        if (request != null) {
            Cookie[] cookies = request.getCookies();
            if (cookies != null) {
                for (Cookie cookie : cookies) {
                    if ("remember_me".equals(cookie.getName())) {
                        rememberMeService.revoke(cookie.getValue());
                        break;
                    }
                }
            }
            if (response != null) {
                response.addHeader("Set-Cookie", CookieUtil.delete(request));
            }
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.invalidate();
            }
        }
        return SUCCESS;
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

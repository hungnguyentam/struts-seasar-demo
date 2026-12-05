package com.demo.interceptor;

import com.demo.model.User;
import com.opensymphony.xwork2.ActionInvocation;
import com.opensymphony.xwork2.interceptor.AbstractInterceptor;
import org.apache.struts2.ServletActionContext;
import org.apache.struts2.interceptor.ServletResponseAware;

import javax.servlet.http.HttpServletResponse;
import java.util.Map;

public class AdminInterceptor extends AbstractInterceptor
        implements ServletResponseAware {

    private HttpServletResponse response;

    @Override
    public String intercept(ActionInvocation invocation) throws Exception {
        Map<String, Object> session = invocation.getInvocationContext().getSession();
        if (session == null) {
            return "login";
        }

        Object currentUser = session.get("currentUser");
        if (currentUser == null) {
            return "login";
        }
        if (!(currentUser instanceof User)
                || !"ADMIN".equals(((User) currentUser).getRole())) {
            HttpServletResponse httpResponse = response;
            if (httpResponse == null) {
                httpResponse = ServletActionContext.getResponse();
            }
            if (httpResponse != null) {
                httpResponse.setStatus(HttpServletResponse.SC_FORBIDDEN);
            }
            return "forbidden";
        }
        return invocation.invoke();
    }

    @Override
    public void setServletResponse(HttpServletResponse response) {
        this.response = response;
    }
}

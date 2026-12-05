<%@ page contentType="text/html;charset=UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
    <title>Struts2 Seasar Demo</title>
    <link rel="stylesheet" href="styles.css" />
</head>
<body>
<div class="page-wrapper">
    <div class="card home-card">
        <c:choose>
            <c:when test="${not empty sessionScope.currentUser}">
                <h2>Xin chào, <c:out value="${sessionScope.currentUser.username}" /></h2>
                <ul>
                    <c:if test="${sessionScope.currentUser.role == 'ADMIN'}">
                        <li><a href="register">Đăng ký</a></li>
                        <li><a href="users">Danh sách đăng ký</a></li>
                    </c:if>
                    <li><a href="change-password">Đổi mật khẩu</a></li>
                    <li>
                        <form action="logout" method="post" style="display:inline">
                            <input type="hidden" name="csrfToken"
                                   value="<c:out value="${sessionScope.csrfToken}" />" />
                            <button type="submit" class="button-primary">Đăng xuất</button>
                        </form>
                    </li>
                </ul>
            </c:when>
            <c:otherwise>
                <h2>Welcome to Struts2 Seasar Demo</h2>
                <ul>
                    <li><a href="login">Đăng nhập</a></li>
                </ul>
            </c:otherwise>
        </c:choose>
    </div>
</div>
</body>
</html>

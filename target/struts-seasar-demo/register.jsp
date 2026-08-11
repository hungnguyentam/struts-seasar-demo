<%@ page contentType="text/html;charset=UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
    <title>Đăng ký</title>
    <link rel="stylesheet" href="styles.css" />
</head>
<body>
<div class="page-wrapper">
    <div class="card">
        <h2>Đăng ký thành viên</h2>
        <c:if test="${not empty message}">
            <div class="alert">${message}</div>
        </c:if>
        <form action="register" method="post">
            <div class="form-field">
                <label>Username:</label>
                <input type="text" name="username" value="${username}" />
            </div>
            <div class="form-field">
                <label>Email:</label>
                <input type="email" name="email" value="${email}" />
            </div>
            <div class="form-field">
                <label>Password:</label>
                <input type="password" name="password" />
            </div>
            <div class="form-field">
                <label>Confirm Password:</label>
                <input type="password" name="confirmPassword" />
            </div>
            <div class="form-field">
                <button class="button-primary" type="submit">Đăng ký</button>
            </div>
        </form>
        <div class="link-row">
            <a href="login">Đã có tài khoản? Đăng nhập</a>
        </div>
    </div>
</div>
</body>
</html>

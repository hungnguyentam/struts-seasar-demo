<%@ page contentType="text/html;charset=UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
    <title>Đăng nhập</title>
    <link rel="stylesheet" href="styles.css" />
    <script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
    <script src="scripts.js"></script>
</head>
<body>
<div class="page-wrapper">
    <div class="card">
        <h2>Đăng nhập</h2>
        <c:if test="${not empty message}">
            <div class="alert"><c:out value="${message}" /></div>
        </c:if>
        <div id="login-error" class="alert" style="display:none"></div>
        <form id="login-form" action="login" method="post">
            <input type="hidden" name="csrfToken" value="<c:out value="${csrfToken}" />" />
            <input type="hidden" name="returnUrl" value="<c:out value="${returnUrl}" />" />
            <div class="form-field">
                <label>Username hoặc Email:</label>
                <input id="login-usernameOrEmail" type="text" name="usernameOrEmail" value="<c:out value="${usernameOrEmail}" />" />
            </div>
            <div class="form-field">
                <label>Password:</label>
                <input id="login-password" type="password" name="password" />
            </div>
            <div class="form-field">
                <label>
                    <input type="checkbox" name="rememberMe" value="true" />
                    Ghi nhớ đăng nhập
                </label>
            </div>
            <div class="form-field">
                <button class="button-primary" type="submit">Đăng nhập</button>
            </div>
        </form>
    </div>
</div>
</body>
</html>

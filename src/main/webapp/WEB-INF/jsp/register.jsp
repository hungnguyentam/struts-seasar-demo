<%@ page contentType="text/html;charset=UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
    <title>Đăng ký</title>
    <link rel="stylesheet" href="styles.css" />
    <script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
    <script src="scripts.js"></script>
</head>
<body>
<div class="page-wrapper">
    <div class="card">
        <h2>Đăng ký thành viên</h2>
        <c:if test="${not empty message}">
            <div class="alert"><c:out value="${message}" /></div>
        </c:if>
        <div id="register-error" class="alert" style="display:none"></div>
        <form id="register-form" action="register" method="post">
            <input type="hidden" name="csrfToken" value="<c:out value="${csrfToken}" />" />
            <div class="form-field">
                <label>Username:</label>
                <input id="register-username" type="text" name="username" value="<c:out value="${username}" />" />
            </div>
            <div class="form-field">
                <label>Email:</label>
                <input id="register-email" type="email" name="email" value="<c:out value="${email}" />" />
            </div>
            <div class="form-field">
                <label>Password:</label>
                <input id="register-password" type="password" name="password" />
            </div>
            <div class="form-field">
                <label>Confirm Password:</label>
                <input id="register-confirmPassword" type="password" name="confirmPassword" />
            </div>
            <div class="form-field">
                <button class="button-primary" type="submit">Đăng ký</button>
            </div>
        </form>
        <div class="link-row">
            <a href="${pageContext.request.contextPath}/users">Quay lại danh sách</a>
        </div>
    </div>
</div>
</body>
</html>

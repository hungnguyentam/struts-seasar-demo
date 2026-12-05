<%@ page contentType="text/html;charset=UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
    <title>Đổi mật khẩu</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles.css" />
</head>
<body>
<div class="page-wrapper">
    <div class="card">
        <h2>Đổi mật khẩu</h2>
        <c:if test="${not empty message}">
            <div class="alert"><c:out value="${message}" /></div>
        </c:if>
        <form action="change-password" method="post">
            <input type="hidden" name="csrfToken"
                   value="<c:out value="${csrfToken}" />" />
            <div class="form-field">
                <label>Mật khẩu hiện tại:</label>
                <input type="password" name="currentPassword" required />
            </div>
            <div class="form-field">
                <label>Mật khẩu mới:</label>
                <input type="password" name="newPassword" minlength="8" required />
            </div>
            <div class="form-field">
                <label>Xác nhận mật khẩu mới:</label>
                <input type="password" name="confirmPassword" minlength="8" required />
            </div>
            <div class="form-field">
                <button class="button-primary" type="submit">Đổi mật khẩu</button>
            </div>
        </form>
        <div class="link-row">
            <a href="${pageContext.request.contextPath}/">Quay lại trang chủ</a>
        </div>
    </div>
</div>
</body>
</html>

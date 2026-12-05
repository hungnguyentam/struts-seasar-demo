<%@ page contentType="text/html;charset=UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
    <title>Danh sách đăng ký</title>
    <link rel="stylesheet" href="styles.css" />
</head>
<body>
<div class="page-wrapper">
    <div class="card home-card">
        <h2>Danh sách đăng ký</h2>
        <c:if test="${not empty flashMessage}">
            <div class="alert"><c:out value="${flashMessage}" /></div>
        </c:if>
        <c:choose>
            <c:when test="${not empty users}">
                <table style="width: 100%; border-collapse: collapse; color: white;">
                    <thead>
                    <tr>
                        <th style="text-align: left; padding: 8px; border-bottom: 1px solid rgba(255,255,255,0.2);">Username</th>
                        <th style="text-align: left; padding: 8px; border-bottom: 1px solid rgba(255,255,255,0.2);">Email</th>
                        <th style="text-align: left; padding: 8px; border-bottom: 1px solid rgba(255,255,255,0.2);">Status</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="user" items="${users}">
                        <tr>
                            <td style="padding: 8px; border-bottom: 1px solid rgba(255,255,255,0.1);"><c:out value="${user.username}" /></td>
                            <td style="padding: 8px; border-bottom: 1px solid rgba(255,255,255,0.1);"><c:out value="${user.email}" /></td>
                            <td style="padding: 8px; border-bottom: 1px solid rgba(255,255,255,0.1);"><c:out value="${user.status}" /></td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </c:when>
            <c:otherwise>
                <p>Chưa có người dùng nào được đăng ký.</p>
            </c:otherwise>
        </c:choose>
        <div class="link-row">
            <a href="${pageContext.request.contextPath}/">Quay lại trang chủ</a>
        </div>
    </div>
</div>
</body>
</html>

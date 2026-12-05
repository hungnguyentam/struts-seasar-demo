<%@ page contentType="text/html;charset=UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
    <title>Welcome</title>
</head>
<body>
<h2>Xin chào, <c:out value="${username}" /></h2>
<p><a href="logout">Đăng xuất</a></p>
</body>
</html>

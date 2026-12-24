<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Admin Login</title>
<link rel="stylesheet" href="css/style.css">
</head>
<body>
<h1>Admin Login</h1>

<c:forEach var="error" items="${errors}">
    <p class="error">${error}</p>
</c:forEach>

<form action="login" method="post">
    <label>Name<br><input type="text" name="name" value="${name}"></label>
    <label>Password<br><input type="password" name="password"></label>
    <button type="submit">Login</button>
</form>
<p><a href="shop">Back to Shop</a></p>
</body>
</html>

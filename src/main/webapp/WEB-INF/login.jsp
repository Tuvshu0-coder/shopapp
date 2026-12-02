<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%--
  S-04 Admin Login. Receives (only after a failed login): errors (M-08) and name.
  type="password" hides the typed characters. The password is never put back.
--%>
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

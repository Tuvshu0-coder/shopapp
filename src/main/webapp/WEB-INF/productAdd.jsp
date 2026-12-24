<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Add Product</title>
<link rel="stylesheet" href="css/style.css">
</head>
<body>
<h1>Add Product</h1>

<c:forEach var="error" items="${errors}">
    <p class="error">${error}</p>
</c:forEach>

<form action="productAdd" method="post">
    <label>Name<br><input type="text" name="name" value="${name}"></label>
    <label>Category<br>
        <select name="categoryId">
            <c:forEach var="c" items="${categoryList}">
                <option value="${c.id}" <c:if test="${categoryId == c.id}">selected</c:if>>${c.name}</option>
            </c:forEach>
        </select>
    </label>
    <label>Price<br><input type="text" name="price" value="${price}"></label>
    <label>Stock<br><input type="text" name="stock" value="${stock}"></label>
    <button type="submit">Add</button>
</form>
<p><a href="products">Back to List</a></p>
</body>
</html>

<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Product List</title>
<link rel="stylesheet" href="css/style.css">
</head>
<body>
<h1>Product List</h1>
<p><a href="productAdd">Add Product</a> <a href="adminMenu">Back to Menu</a></p>

<c:if test="${empty productList}">
    <p>There are no products.</p>
</c:if>

<c:if test="${not empty productList}">
<table>
    <tr><th>ID</th><th>Name</th><th>Category</th><th>Price</th><th>Stock</th><th></th></tr>
    <c:forEach var="p" items="${productList}">
    <tr>
        <td>${p.id}</td>
        <td>${p.name}</td>
        <td>${p.categoryName}</td>
        <td>${p.price}</td>
        <td>${p.stock}</td>
        <td><a href="productDetail?id=${p.id}">Detail</a></td>
    </tr>
    </c:forEach>
</table>
</c:if>
</body>
</html>

<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%--
  S-02 Product Detail (admin). Receives: product (Product).
  No JSTL tags here, so the taglib line is not needed.
  Delete = a POST form with the id in a hidden field (no confirmation screen; F-23 is optional).
--%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Product Detail</title>
<link rel="stylesheet" href="css/style.css">
</head>
<body>
<h1>Product Detail</h1>
<table>
    <tr><th>ID</th><td>${product.id}</td></tr>
    <tr><th>Name</th><td>${product.name}</td></tr>
    <tr><th>Category</th><td>${product.categoryName}</td></tr>
    <tr><th>Price</th><td>${product.price}</td></tr>
    <tr><th>Stock</th><td>${product.stock}</td></tr>
</table>
<form action="productDelete" method="post">
    <input type="hidden" name="id" value="${product.id}">
    <button type="submit">Delete</button>
</form>
<p><a href="products">Back to List</a></p>
</body>
</html>

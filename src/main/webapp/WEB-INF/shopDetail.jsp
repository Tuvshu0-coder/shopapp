<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%--
  S-07 Product Detail for customers. Receives: product.
  The title is the product name. "Order" is a GET form that opens /order?id=...
--%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>${product.name}</title>
<link rel="stylesheet" href="css/style.css">
</head>
<body class="customer">
<h1>${product.name}</h1>
<table>
    <tr><th>Category</th><td>${product.categoryName}</td></tr>
    <tr><th>Price</th><td>${product.price}</td></tr>
    <tr><th>Stock</th><td>${product.stock}</td></tr>
</table>
<form action="order" method="get">
    <input type="hidden" name="id" value="${product.id}">
    <button type="submit">Order</button>
</form>
<p><a href="shop">Back to Shop</a></p>
</body>
</html>

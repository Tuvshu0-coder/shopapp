<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%--
  S-05 Admin Menu. Only links. "Logout" just goes to the Shop: no session is used,
  so there is nothing to forget (要件定義書 7, No.1).
--%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Admin Menu</title>
<link rel="stylesheet" href="css/style.css">
</head>
<body>
<h1>Admin Menu</h1>
<ul>
    <li><a href="products">Product List</a></li>
    <li><a href="productAdd">Add Product</a></li>
    <li><a href="orders">Order List</a></li>
    <li><a href="sales">Sales Report</a></li>
</ul>
<p><a href="shop">Logout</a></p>
</body>
</html>

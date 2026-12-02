<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%--
  S-11 Sales Report (admin). Receives: totalSales (int), productSales and categorySales
  (List<Sales>). Sales = price x quantity, delivery fees NOT included.
--%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Sales Report</title>
<link rel="stylesheet" href="css/style.css">
</head>
<body>
<h1>Sales Report</h1>
<p><a href="adminMenu">Back to Menu</a></p>
<p>Total sales: <b>${totalSales}</b></p>

<c:if test="${empty productSales}">
    <p>There are no orders.</p>  <%-- M-12 --%>
</c:if>

<c:if test="${not empty productSales}">
<h2>By Product</h2>
<table>
    <tr><th>Product</th><th>Quantity</th><th>Sales</th></tr>
    <c:forEach var="s" items="${productSales}">
    <tr><td>${s.name}</td><td>${s.quantity}</td><td>${s.amount}</td></tr>
    </c:forEach>
</table>

<h2>By Category</h2>
<table>
    <tr><th>Category</th><th>Quantity</th><th>Sales</th></tr>
    <c:forEach var="s" items="${categorySales}">
    <tr><td>${s.name}</td><td>${s.quantity}</td><td>${s.amount}</td></tr>
    </c:forEach>
</table>
</c:if>
</body>
</html>

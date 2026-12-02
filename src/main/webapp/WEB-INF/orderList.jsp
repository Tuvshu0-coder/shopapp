<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- S-10 Order List (admin). Receives: orderList (newest first, with userName from the JOIN). --%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Order List</title>
<link rel="stylesheet" href="css/style.css">
</head>
<body>
<h1>Order List</h1>
<p><a href="adminMenu">Back to Menu</a></p>

<c:if test="${empty orderList}">
    <p>There are no orders.</p>  <%-- M-12 --%>
</c:if>

<c:if test="${not empty orderList}">
<table>
    <tr><th>ID</th><th>Date</th><th>Customer</th><th>Product</th><th>Quantity</th>
        <th>Amount</th><th>Delivery</th><th>Delivery Fee</th><th>Total</th></tr>
    <c:forEach var="o" items="${orderList}">
    <tr>
        <td>${o.id}</td>
        <td>${o.orderedAt}</td>
        <td>${o.userName}</td>
        <td>${o.productName}</td>
        <td>${o.quantity}</td>
        <td>${o.amount}</td>
        <td>${o.deliveryName}</td>
        <td>${o.deliveryFee}</td>
        <td>${o.total}</td>
    </tr>
    </c:forEach>
</table>
</c:if>
</body>
</html>

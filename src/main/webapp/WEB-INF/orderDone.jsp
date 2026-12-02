<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%--
  S-09 Order Complete + Order History. Receives: order (this order), orderList (history).
  ${order.amount} and ${order.total} call getAmount()/getTotal(): calculated, not stored.
--%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Thank you for your order</title>
<link rel="stylesheet" href="css/style.css">
</head>
<body class="customer">
<h1>Thank you for your order</h1>
<p class="success">Your order has been placed.</p>  <%-- M-11 --%>

<table>
    <tr><th>Name</th><td>${order.userName}</td></tr>
    <tr><th>Product</th><td>${order.productName}</td></tr>
    <tr><th>Price</th><td>${order.price}</td></tr>
    <tr><th>Quantity</th><td>${order.quantity}</td></tr>
    <tr><th>Amount</th><td>${order.amount}</td></tr>
    <tr><th>Delivery</th><td>${order.deliveryName}</td></tr>
    <tr><th>Delivery Fee</th><td>${order.deliveryFee}</td></tr>
    <tr><th>Total</th><td>${order.total}</td></tr>
</table>

<h2>Your Order History</h2>
<table>
    <tr><th>ID</th><th>Date</th><th>Product</th><th>Quantity</th><th>Delivery</th><th>Total</th></tr>
    <c:forEach var="o" items="${orderList}">
    <tr>
        <td>${o.id}</td>
        <td>${o.orderedAt}</td>
        <td>${o.productName}</td>
        <td>${o.quantity}</td>
        <td>${o.deliveryName}</td>
        <td>${o.total}</td>
    </tr>
    </c:forEach>
</table>
<p><a href="shop">Back to Shop</a></p>
</body>
</html>

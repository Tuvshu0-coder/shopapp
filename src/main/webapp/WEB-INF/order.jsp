<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%--
  S-08 Order (customer). Receives: product, deliveryList (List<Delivery>), and after a
  mistake also errors + name/quantity/deliveryName.
  Quantity shows 1 the first time ("empty quantity ? 1 : quantity").
--%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Order</title>
<link rel="stylesheet" href="css/style.css">
</head>
<body class="customer">
<h1>Order</h1>
<table>
    <tr><th>Product</th><td>${product.name}</td></tr>
    <tr><th>Price</th><td>${product.price}</td></tr>
    <tr><th>Stock</th><td>${product.stock}</td></tr>
</table>

<%-- M-08 to M-10 --%>
<c:forEach var="error" items="${errors}">
    <p class="error">${error}</p>
</c:forEach>

<form action="order" method="post">
    <input type="hidden" name="id" value="${product.id}">
    <label>Name<br><input type="text" name="name" value="${name}"></label>
    <label>Password<br><input type="password" name="password"></label>
    <label>Quantity<br><input type="text" name="quantity" value="${empty quantity ? 1 : quantity}"></label>
    <label>Delivery<br>
        <select name="deliveryName">
            <%-- d is a StandardDelivery or ExpressDelivery; ${d.name} calls getName() --%>
            <c:forEach var="d" items="${deliveryList}">
                <option value="${d.name}" <c:if test="${deliveryName == d.name}">selected</c:if>>${d.name}</option>
            </c:forEach>
        </select>
    </label>
    <button type="submit">Order</button>
</form>
<p>Standard: 5000 (free if the amount is 50000 or more) / Express: 10000</p>
<p><a href="shopDetail?id=${product.id}">Back</a></p>
</body>
</html>

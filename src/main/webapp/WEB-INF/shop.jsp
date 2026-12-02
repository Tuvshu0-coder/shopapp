<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%--
  S-06 Shop (customer, orange: <body class="customer">).
  Receives: productList, count, categoryList, keyword, categoryId, sort.
  ONE form with method="get" holds keyword + category + sort, so both the Search and
  the Sort button send ALL conditions (F-02 to F-04 work together).
--%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Shop</title>
<link rel="stylesheet" href="css/style.css">
</head>
<body class="customer">
<h1>Shop</h1>

<form action="shop" method="get">
    <input type="text" name="keyword" value="${keyword}" placeholder="Keyword">
    <select name="categoryId">
        <option value="0">All categories</option>
        <c:forEach var="c" items="${categoryList}">
            <option value="${c.id}" <c:if test="${categoryId == c.id}">selected</c:if>>${c.name}</option>
        </c:forEach>
    </select>
    <button type="submit">Search</button>
    <select name="sort">
        <option value="idAsc" <c:if test="${sort == 'idAsc'}">selected</c:if>>ID: low to high</option>
        <option value="idDesc" <c:if test="${sort == 'idDesc'}">selected</c:if>>ID: high to low</option>
        <option value="priceAsc" <c:if test="${sort == 'priceAsc'}">selected</c:if>>Price: low to high</option>
        <option value="priceDesc" <c:if test="${sort == 'priceDesc'}">selected</c:if>>Price: high to low</option>
    </select>
    <button type="submit">Sort</button>
</form>

<p>${count} products found.</p>  <%-- M-02 --%>

<c:if test="${empty productList}">
    <p>There are no products.</p>  <%-- M-01 --%>
</c:if>

<c:if test="${not empty productList}">
<table>
    <tr><th>Name</th><th>Category</th><th>Price</th><th></th></tr>
    <c:forEach var="p" items="${productList}">
    <tr>
        <td>${p.name}</td>
        <td>${p.categoryName}</td>
        <td>${p.price}</td>
        <td><a href="shopDetail?id=${p.id}">Detail</a></td>
    </tr>
    </c:forEach>
</table>
</c:if>

<p><a href="login">Admin Login</a></p>
</body>
</html>

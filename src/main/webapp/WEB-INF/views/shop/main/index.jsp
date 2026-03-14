<%--
  Created by IntelliJ IDEA.
  User: nhn
  Date: 2023/11/08
  Time: 10:20 AM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" session="false" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<div class="row row-cols-1 row-cols-sm-2 row-cols-md-3 g-3">
    <c:forEach var="product" items="${productList}">
        <div class="col">
            <div class="card shadow-sm">
                <img src="${empty product.thumbnail ? '/resources/no-image.png' : product.thumbnail}"
                     class="card-img-top" style="height: 225px; object-fit: cover;" alt="${product.productName}">
                <div class="card-body">
                    <h6 class="card-title">${product.productName}</h6>
                    <p class="card-text text-truncate">${product.description}</p>
                    <div class="d-flex justify-content-between align-items-center">
                        <strong><fmt:formatNumber value="${product.price}" pattern="#,###"/>P</strong>
                        <a href="/product.do?productId=${product.productId}"
                           class="btn btn-sm btn-outline-primary">상세보기</a>
                    </div>
                </div>
            </div>
        </div>
    </c:forEach>
</div>
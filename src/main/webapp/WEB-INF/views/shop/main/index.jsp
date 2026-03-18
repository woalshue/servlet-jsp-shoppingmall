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

                    <div class="mb-1">
                        <c:forEach var="category" items="${productCategoryMap[product.productId]}">
                            <span class="badge bg-secondary">${category.name}</span>
                        </c:forEach>
                    </div>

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

<div>
    <c:if test="${not empty recentProductList}">
        <div class="mt-5">
            <h5 class="mb-3">최근 본 상품</h5>
            <div class="row row-cols-2 row-cols-md-5 g-2">
                <c:forEach var="recent" items="${recentProductList}">
                    <div class="col">
                        <a href="/product.do?productId=${recent.productId}" class="text-decoration-none">
                            <div class="card shadow-sm h-100">
                                <img src="${empty recent.thumbnail ? '/resources/no-image.png' : recent.thumbnail}"
                                     class="card-img-top" style="height: 100px; object-fit: cover;">
                                <div class="card-body p-2">
                                    <p class="card-text small text-truncate mb-0">${recent.productName}</p>
                                    <small class="text-primary">
                                        <fmt:formatNumber value="${recent.price}" pattern="#,###"/>P
                                    </small>
                                </div>
                            </div>
                        </a>
                    </div>
                </c:forEach>
            </div>
        </div>
    </c:if>
</div>

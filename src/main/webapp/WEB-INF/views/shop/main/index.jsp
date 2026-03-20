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

<div class="row">
    <%-- 카테고리 사이드바 --%>
    <div class="col-md-2">
        <nav>
            <h6 class="mb-3" style="font-size: x-large">카테고리</h6>
            <ul class="list-unstyled">
                <li class="mb-1">
                    <a href="/index"
                       class="${empty categoryId ? 'fw-bold text-primary' : 'text-dark text-decoration-none'}">
                        전체
                    </a>
                </li>
                <c:forEach var="category" items="${categoryList}">
                    <li class="mb-1" style="font-size: large">
                        <a href="/index?categoryId=${category.categoryId}"
                           class="${categoryId == category.categoryId ? 'fw-bold text-primary' : 'text-dark text-decoration-none'}">
                                ${category.name}
                        </a>
                    </li>
                </c:forEach>
            </ul>
        </nav>
    </div>

    <%-- 상품 목록 --%>
    <div class="col-md-10">
        <div class="row row-cols-1 row-cols-sm-2 row-cols-md-3 g-3">
            <c:choose>
                <c:when test="${empty productPage.content}">
                    <div class="alert alert-info">상품이 없습니다.</div>
                </c:when>
                <c:otherwise>
                    <c:forEach var="product" items="${productPage.content}">
                        <div class="col">
                            <div class="card shadow-sm">
                                <img src="${empty product.thumbnail ? '/resources/no-image.png' : product.thumbnail}"
                                     class="card-img-top" style="height: 225px; object-fit: cover;"
                                     alt="${product.productName}">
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
                                        <a href="/product?productId=${product.productId}"
                                           class="btn btn-sm btn-outline-primary">상세보기</a>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </c:forEach>
                </c:otherwise>
            </c:choose>
        </div>

        <%-- 페이징 --%>
        <nav class="mt-4">
            <ul class="pagination justify-content-center">
                <c:if test="${productPage.currentPage > 1}">
                    <li class="page-item">
                        <a class="page-link"
                           href="/index?page=${productPage.currentPage - 1}&categoryId=${categoryId}&keyword=${keyword}">이전</a>
                    </li>
                </c:if>
                <c:forEach begin="1" end="${productPage.totalPage}" var="i">
                    <li class="page-item ${productPage.currentPage == i ? 'active' : ''}">
                        <a class="page-link"
                           href="/index?page=${i}&categoryId=${categoryId}&keyword=${keyword}">${i}</a>
                    </li>
                </c:forEach>
                <c:if test="${productPage.currentPage < productPage.totalPage}">
                    <li class="page-item">
                        <a class="page-link"
                           href="/index?page=${productPage.currentPage + 1}&categoryId=${categoryId}&keyword=${keyword}">다음</a>
                    </li>
                </c:if>
            </ul>
        </nav>
    </div>
</div>

<%-- 최근 본 상품 --%>
<c:if test="${not empty recentProductList}">
    <div class="mt-5">
        <h5 class="mb-3">최근 본 상품</h5>
        <div class="row row-cols-2 row-cols-md-5 g-2">
            <c:forEach var="recent" items="${recentProductList}">
                <div class="col">
                    <a href="/product?productId=${recent.productId}" class="text-decoration-none">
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
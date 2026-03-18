<%--
  Created by IntelliJ IDEA.
  User: changheecho
  Date: 3/14/26
  Time: 15:21
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" session="false" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<div class="container">
    <h2 class="mb-4">마이페이지</h2>

    <div class="card mb-4">
        <div class="card-body">
            <h5><strong>${user.userName}</strong>님 환영합니다!</h5> <!-- sessionScope.loginUser 에서 변경했음 -->
            <p>보유 포인트: <strong><fmt:formatNumber value="${user.userPoint}" pattern="#,###"/>P</strong></p> <!-- sessionScope.loginUser 에서 변경했음 -->
        </div>
    </div>

    <div class="row g-3">
        <div class="col-md-4">
            <a href="/mypage/orders.do" class="btn btn-outline-primary w-100 py-3">내 주문 목록</a>
        </div>
        <div class="col-md-4">
            <a href="/mypage/point.do" class="btn btn-outline-success w-100 py-3">포인트 이력</a>
        </div>
        <div class="col-md-4">
            <a href="/mypage/address.do" class="btn btn-outline-secondary w-100 py-3">주소 관리</a>
        </div>
        <div class="col-md-3">
            <a href="/mypage/edit.do" class="btn btn-outline-warning w-100 py-3">회원정보 수정</a>
        </div>
    </div>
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
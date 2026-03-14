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
            <h5>${sessionScope.loginUser.userName}님 환영합니다!</h5>
            <p>보유 포인트: <strong><fmt:formatNumber value="${sessionScope.loginUser.userPoint}" pattern="#,###"/>P</strong></p>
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
    </div>
</div>
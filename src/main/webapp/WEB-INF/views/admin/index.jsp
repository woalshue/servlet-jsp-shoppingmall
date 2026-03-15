<%--
  Created by IntelliJ IDEA.
  User: changheecho
  Date: 3/15/26
  Time: 13:23
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" session="false" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<div class="container">
    <h2 class="mb-4">관리자 대시보드</h2>

    <div class="row g-3 mb-4">
        <div class="col-md-3">
            <div class="card text-white bg-primary">
                <div class="card-body">
                    <h6 class="card-title">전체 유저</h6>
                    <h3>${userTotalCount}</h3>
                </div>
            </div>
        </div>
        <div class="col-md-3">
            <div class="card text-white bg-success">
                <div class="card-body">
                    <h6 class="card-title">전체 상품</h6>
                    <h3>${productTotalCount}</h3>
                </div>
            </div>
        </div>
        <div class="col-md-3">
            <div class="card text-white bg-warning">
                <div class="card-body">
                    <h6 class="card-title">전체 주문</h6>
                    <h3>${orderTotalCount}</h3>
                </div>
            </div>
        </div>
        <div class="col-md-3">
            <div class="card text-white bg-danger">
                <div class="card-body">
                    <h6 class="card-title">취소 주문</h6>
                    <h3>${cancelledTotalCount}</h3>
                </div>
            </div>
        </div>
    </div>

    <div class="row g-3 mb-4">
        <div class="col-md-4">
            <div class="card">
                <div class="card-body text-center">
                    <h6>확인중</h6>
                    <h4>${confirmedTotalCount}</h4>
                </div>
            </div>
        </div>
        <div class="col-md-4">
            <div class="card">
                <div class="card-body text-center">
                    <h6>배송중</h6>
                    <h4>${shippingTotalCount}</h4>
                </div>
            </div>
        </div>
        <div class="col-md-4">
            <div class="card">
                <div class="card-body text-center">
                    <h6>배송완료</h6>
                    <h4>${deliveredTotalCount}</h4>
                </div>
            </div>
        </div>
    </div>

    <div class="row g-3">
        <div class="col-md-3">
            <a href="/admin/product.do" class="btn btn-outline-primary w-100 py-3">상품 관리</a>
        </div>
        <div class="col-md-3">
            <a href="/admin/category.do" class="btn btn-outline-secondary w-100 py-3">카테고리 관리</a>
        </div>
        <div class="col-md-3">
            <a href="/admin/order.do" class="btn btn-outline-warning w-100 py-3">주문 관리</a>
        </div>
        <div class="col-md-3">
            <a href="/admin/user.do" class="btn btn-outline-danger w-100 py-3">유저 관리</a>
        </div>
    </div>

    <%-- 포인트 정책 변경 --%>
    <div class="card mt-4">
        <div class="card-header">포인트 적립 정책 변경</div>
        <div class="card-body">
            <form action="/admin/point/policy.do" method="post" class="d-flex gap-2">
                <input type="number" name="rate" class="form-control" placeholder="적립률 입력 (예: 10 = 10%)" step="0.1" required>
                <button type="submit" class="btn btn-primary">변경</button>
            </form>
        </div>
    </div>
</div>
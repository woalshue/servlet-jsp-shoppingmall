<%--
  Created by IntelliJ IDEA.
  User: changheecho
  Date: 3/14/26
  Time: 14:19
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" session="false" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<div class="container">
    <h2 class="mb-4">주문 상세</h2>

    <div class="card mb-4">
        <div class="card-header">주문 정보</div>
        <div class="card-body">
            <p>주문번호: ${order.orderId}</p>
            <p>주문일자: ${order.createdAt.toString().substring(0, 19).replace('T', ' ')}</p>
            <p>배송지: ${order.deliveryAddress}</p>
            <p>주문상태: ${order.status}</p>
            <p>사용 포인트: <fmt:formatNumber value="${order.totalPrice}" pattern="#,###"/>P</p>
            <p>적립 포인트: <fmt:formatNumber value="${order.pointEarned}" pattern="#,###"/>P</p>
        </div>
    </div>

    <table class="table table-hover">
        <thead class="table-dark">
        <tr>
            <th>상품번호</th>
            <th>상품이름</th>
            <th>수량</th>
            <th>단가</th>
            <th>합계</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach var="item" items="${orderItems}">
            <tr>
                <td>${item.productId}</td>
                <td>${productNameMap[item.productId]}</td>
                <td>${item.quantity}</td>
                <td><fmt:formatNumber value="${item.price}" pattern="#,###"/>P</td>
                <td><fmt:formatNumber value="${item.price * item.quantity}" pattern="#,###"/>P</td>
            </tr>
        </c:forEach>
        </tbody>
        <tfoot>

        <tr class="table-secondary">

            <td colspan="4" class="text-end fw-bold">총 합계</td>

            <td class="fw-bold">
                <fmt:formatNumber value="${order.totalPrice}" pattern="#,###"/>P
            </td>
        </tr>
        </tfoot>
    </table>

    <a href="/mypage/orders" class="btn btn-outline-secondary">주문 목록으로</a>
</div>
<%--
  Created by IntelliJ IDEA.
  User: changheecho
  Date: 3/15/26
  Time: 18:41
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" session="false" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<div class="container">
    <h2 class="mb-4">주문 관리</h2>

    <c:choose>
        <c:when test="${empty orderPage.content}">
            <div class="alert alert-info">주문 내역이 없습니다.</div>
        </c:when>
        <c:otherwise>
            <table class="table table-hover">
                <thead class="table-dark">
                <tr>
                    <th>주문번호</th>
                    <th>유저ID</th>
                    <th>총액</th>
                    <th>배송지</th>
                    <th>주문일자</th>
                    <th>상태</th>
                    <th>상태변경</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="order" items="${orderPage.content}">
                    <tr>
                        <td>${order.orderId}</td>
                        <td>${order.userId}</td>
                        <td><fmt:formatNumber value="${order.totalPrice}" pattern="#,###"/>P</td>
                        <td>${order.deliveryAddress}</td>
                        <td>${order.createdAt.toString().substring(0, 19).replace('T', ' ')}</td>
                        <td>${order.status}</td>
                        <td>
                            <form action="/admin/order/status" method="post" class="d-flex gap-1">
                                <input type="hidden" name="orderId" value="${order.orderId}">
                                <select name="status" class="form-select form-select-sm">
                                    <option value="CONFIRMED" ${order.status == 'CONFIRMED' ? 'selected' : ''}>확인중</option>
                                    <option value="SHIPPING" ${order.status == 'SHIPPING' ? 'selected' : ''}>배송중</option>
                                    <option value="DELIVERED" ${order.status == 'DELIVERED' ? 'selected' : ''}>배송완료</option>
                                    <option value="CANCELLED" ${order.status == 'CANCELLED' ? 'selected' : ''}>취소</option>
                                </select>
                                <button type="submit" class="btn btn-sm btn-primary">변경</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>

            <%-- 페이징 --%>
            <nav>
                <ul class="pagination justify-content-center">
                    <c:if test="${orderPage.currentPage > 1}">
                        <li class="page-item">
                            <a class="page-link" href="/admin/order?page=${orderPage.currentPage - 1}">이전</a>
                        </li>
                    </c:if>
                    <c:forEach begin="1" end="${orderPage.totalPage}" var="i">
                        <li class="page-item ${orderPage.currentPage == i ? 'active' : ''}">
                            <a class="page-link" href="/admin/order?page=${i}">${i}</a>
                        </li>
                    </c:forEach>
                    <c:if test="${orderPage.currentPage < orderPage.totalPage}">
                        <li class="page-item">
                            <a class="page-link" href="/admin/order?page=${orderPage.currentPage + 1}">다음</a>
                        </li>
                    </c:if>
                </ul>
            </nav>
        </c:otherwise>
    </c:choose>

    <a href="/admin/index" class="btn btn-outline-secondary mt-3">관리자 메인으로</a>
</div>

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
    <h2 class="mb-4">내 주문 목록</h2>

    <c:choose>
        <c:when test="${empty orderPage.content}">
            <div class="alert alert-info">주문 내역이 없습니다.</div>
        </c:when>
        <c:otherwise>
            <table class="table table-hover">
                <thead class="table-dark">
                <tr>
                    <th>주문번호</th>
                    <th>주문일자</th>
                    <th>총액</th>
                    <th>상태</th>
                    <th>최소</th>
                    <th>상세</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="order" items="${orderPage.content}">
                    <tr>
                        <td>${order.orderId}</td>
                        <td>${order.createdAt.toString().substring(0, 19).replace('T', ' ')}</td>
                        <td><fmt:formatNumber value="${order.totalPrice}" pattern="#,###"/>P</td>
                        <td>${order.status}</td>
                        <td>
                            <c:if test="${order.status eq 'CONFIRMED'}">
                                <form action="/mypage/cancel" method="post">
                                    <input type="hidden" name="orderId" value="${order.orderId}">
                                    <button type="submit" class="btn btn-sm btn-outline-danger"
                                            onclick="return confirm('주문을 취소하시겠습니까?')">취소</button>
                                </form>
                            </c:if>
                        </td>
                        <td>
                            <a href="/order/order_detail?orderId=${order.orderId}"
                               class="btn btn-sm btn-outline-primary">상세보기</a>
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
                            <a class="page-link" href="/mypage/orders?page=${orderPage.currentPage - 1}">이전</a>
                        </li>
                    </c:if>
                    <c:forEach begin="1" end="${orderPage.totalPage}" var="i">
                        <li class="page-item ${orderPage.currentPage == i ? 'active' : ''}">
                            <a class="page-link" href="/mypage/orders?page=${i}">${i}</a>
                        </li>
                    </c:forEach>
                    <c:if test="${orderPage.currentPage < orderPage.totalPage}">
                        <li class="page-item">
                            <a class="page-link" href="/mypage/orders?page=${orderPage.currentPage + 1}">다음</a>
                        </li>
                    </c:if>
                </ul>
            </nav>
        </c:otherwise>
    </c:choose>

    <a href="/mypage/index" class="btn btn-outline-secondary">마이페이지로</a>
</div>
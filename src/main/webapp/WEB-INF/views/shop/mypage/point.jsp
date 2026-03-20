<%--
  Created by IntelliJ IDEA.
  User: changheecho
  Date: 3/14/26
  Time: 16:20
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" session="false" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<div class="container">
    <h2 class="mb-4">포인트 이력</h2>

    <c:choose>
        <c:when test="${empty pointHistoryPage.content}">
            <div class="alert alert-info">포인트 이력이 없습니다.</div>
        </c:when>
        <c:otherwise>
            <table class="table table-hover">
                <thead class="table-dark">
                <tr>
                    <th>일자</th>
                    <th>내용</th>
                    <th>포인트</th>
                    <th>주문번호</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="history" items="${pointHistoryPage.content}">
                    <tr>
                        <td>${history.createdAt.toString().substring(0, 19).replace('T', ' ')}</td>
                        <td>${history.description}</td>
                        <td class="${history.point > 0 ? 'text-success' : 'text-danger'}">
                            <fmt:formatNumber value="${history.point}" pattern="#,###"/>P
                        </td>
                        <td>
                            <c:choose>
                                <c:when test="${not empty history.orderId}">
                                    <a href="/order/order_detail?orderId=${history.orderId}">${history.orderId}</a>
                                </c:when>
                                <c:otherwise>-</c:otherwise>
                            </c:choose>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>

            <%-- 페이징 --%>
            <nav>
                <ul class="pagination justify-content-center">
                    <c:if test="${pointHistoryPage.currentPage > 1}">
                        <li class="page-item">
                            <a class="page-link" href="/mypage/point?page=${pointHistoryPage.currentPage - 1}">이전</a>
                        </li>
                    </c:if>
                    <c:forEach begin="1" end="${pointHistoryPage.totalPage}" var="i">
                        <li class="page-item ${pointHistoryPage.currentPage == i ? 'active' : ''}">
                            <a class="page-link" href="/mypage/point?page=${i}">${i}</a>
                        </li>
                    </c:forEach>
                    <c:if test="${pointHistoryPage.currentPage < pointHistoryPage.totalPage}">
                        <li class="page-item">
                            <a class="page-link" href="/mypage/point?page=${pointHistoryPage.currentPage + 1}">다음</a>
                        </li>
                    </c:if>
                </ul>
            </nav>
        </c:otherwise>
    </c:choose>

    <a href="/mypage/index" class="btn btn-outline-secondary">마이페이지로</a>
</div>
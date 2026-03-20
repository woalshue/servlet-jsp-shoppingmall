<%--
  Created by IntelliJ IDEA.
  User: changheecho
  Date: 3/15/26
  Time: 19:23
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" session="false" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<div class="container">
    <h2 class="mb-4">유저 관리</h2>

    <%-- 상태 필터 --%>
    <div class="btn-group mb-3">
        <a href="/admin/user?roleFilter=${roleFilter}&rolePg=${rolePg}"
           class="btn btn-outline-secondary ${empty filter ? 'active' : ''}">전체</a>
        <a href="/admin/user?filter=active&roleFilter=${roleFilter}&rolePg=${rolePg}"
           class="btn btn-outline-secondary ${'active' eq filter ? 'active' : ''}">활성</a>
        <a href="/admin/user?filter=deleted&roleFilter=${roleFilter}&rolePg=${rolePg}"
           class="btn btn-outline-secondary ${'deleted' eq filter ? 'active' : ''}">탈퇴</a>
    </div>

    <c:choose>
        <c:when test="${empty userPage.content}">
            <div class="alert alert-info">유저가 없습니다.</div>
        </c:when>
        <c:otherwise>
            <table class="table table-hover">
                <thead class="table-dark">
                <tr>
                    <th>유저ID</th>
                    <th>이름</th>
                    <th>권한</th>
                    <th>포인트</th>
                    <th>가입일</th>
                    <th>상태</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="user" items="${userPage.content}">
                    <tr>
                        <td>${user.userId}</td>
                        <td>${user.userName}</td>
                        <td>${user.userAuth}</td>
                        <td><fmt:formatNumber value="${user.userPoint}" pattern="#,###"/>P</td>
                        <td>${user.createdAt.toString().substring(0, 19).replace('T', ' ')}</td>
                        <td>
                            <c:choose>
                                <c:when test="${user.deleted}">
                                    <span class="badge bg-danger">탈퇴</span>
                                </c:when>
                                <c:otherwise>
                                    <span class="badge bg-success">활성</span>
                                </c:otherwise>
                            </c:choose>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>

            <nav>
                <ul class="pagination justify-content-center">
                    <c:if test="${userPage.currentPage > 1}">
                        <li class="page-item">
                            <a class="page-link"
                               href="/admin/user?page=${userPage.currentPage - 1}&filter=${filter}&roleFilter=${roleFilter}&rolePg=${rolePg}">이전</a>
                        </li>
                    </c:if>
                    <c:forEach begin="1" end="${userPage.totalPage}" var="i">
                        <li class="page-item ${userPage.currentPage == i ? 'active' : ''}">
                            <a class="page-link"
                               href="/admin/user?page=${i}&filter=${filter}&roleFilter=${roleFilter}&rolePg=${rolePg}">${i}</a>
                        </li>
                    </c:forEach>
                    <c:if test="${userPage.currentPage < userPage.totalPage}">
                        <li class="page-item">
                            <a class="page-link"
                               href="/admin/user?page=${userPage.currentPage + 1}&filter=${filter}&roleFilter=${roleFilter}&rolePg=${rolePg}">다음</a>
                        </li>
                    </c:if>
                </ul>
            </nav>
        </c:otherwise>
    </c:choose>

    <hr class="my-4"/>

    <%-- 권한 필터 --%>
    <div class="btn-group mb-3">
        <a href="/admin/user?filter=${filter}&page=${pg}"
           class="btn btn-outline-secondary ${empty roleFilter ? 'active' : ''}">전체</a>
        <a href="/admin/user?filter=${filter}&roleFilter=ROLE_USER&page=${pg}"
           class="btn btn-outline-secondary ${'ROLE_USER' eq roleFilter ? 'active' : ''}">사용자</a>
        <a href="/admin/user?filter=${filter}&roleFilter=ROLE_ADMIN&page=${pg}"
           class="btn btn-outline-secondary ${'ROLE_ADMIN' eq roleFilter ? 'active' : ''}">관리자</a>
    </div>

    <c:choose>
        <c:when test="${empty rolePage.content}">
            <div class="alert alert-info">유저가 없습니다.</div>
        </c:when>
        <c:otherwise>
            <table class="table table-hover">
                <thead class="table-dark">
                <tr>
                    <th>유저ID</th>
                    <th>이름</th>
                    <th>권한</th>
                    <th>포인트</th>
                    <th>가입일</th>
                    <th>상태</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="user" items="${rolePage.content}">
                    <tr>
                        <td>${user.userId}</td>
                        <td>${user.userName}</td>
                        <td>${user.userAuth}</td>
                        <td><fmt:formatNumber value="${user.userPoint}" pattern="#,###"/>P</td>
                        <td>${user.createdAt.toString().substring(0, 19).replace('T', ' ')}</td>
                        <td>
                            <c:choose>
                                <c:when test="${user.deleted}">
                                    <span class="badge bg-danger">탈퇴</span>
                                </c:when>
                                <c:otherwise>
                                    <span class="badge bg-success">활성</span>
                                </c:otherwise>
                            </c:choose>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>

            <nav>
                <ul class="pagination justify-content-center">
                    <c:if test="${rolePage.currentPage > 1}">
                        <li class="page-item">
                            <a class="page-link"
                               href="/admin/user?rolePg=${rolePage.currentPage - 1}&filter=${filter}&roleFilter=${roleFilter}&page=${pg}">이전</a>
                        </li>
                    </c:if>
                    <c:forEach begin="1" end="${rolePage.totalPage}" var="i">
                        <li class="page-item ${rolePage.currentPage == i ? 'active' : ''}">
                            <a class="page-link"
                               href="/admin/user?rolePg=${i}&filter=${filter}&roleFilter=${roleFilter}&page=${pg}">${i}</a>
                        </li>
                    </c:forEach>
                    <c:if test="${rolePage.currentPage < rolePage.totalPage}">
                        <li class="page-item">
                            <a class="page-link"
                               href="/admin/user?rolePg=${rolePage.currentPage + 1}&filter=${filter}&roleFilter=${roleFilter}&page=${pg}">다음</a>
                        </li>
                    </c:if>
                </ul>
            </nav>
        </c:otherwise>
    </c:choose>

    <a href="/admin/index" class="btn btn-outline-secondary mt-3">관리자 메인으로</a>
</div>
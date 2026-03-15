<%--
  Created by IntelliJ IDEA.
  User: changheecho
  Date: 3/15/26
  Time: 14:50
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" session="false" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<div class="container">
    <h2 class="mb-4">카테고리 관리</h2>

    <form action="/admin/category/add.do" method="post" class="d-flex gap-2 mb-4">
        <input type="text" name="name" class="form-control" placeholder="카테고리명 입력" required>
        <button type="submit" class="btn btn-primary">등록</button>
    </form>

    <c:choose>
        <c:when test="${empty categoryList}">
            <div class="alert alert-info">등록된 카테고리가 없습니다.</div>
        </c:when>
        <c:otherwise>
            <table class="table table-hover">
                <thead class="table-dark">
                <tr>
                    <th>번호</th>
                    <th>카테고리명</th>
                    <th>관리</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="category" items="${categoryList}">
                    <tr>
                        <td>${category.categoryId}</td>
                        <td>${category.name}</td>
                        <td>
                            <form action="/admin/category/delete.do" method="post">
                                <input type="hidden" name="categoryId" value="${category.categoryId}">
                                <button type="submit" class="btn btn-sm btn-danger">삭제</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>

    <a href="/admin/index.do" class="btn btn-outline-secondary mt-3">관리자 메인으로</a>
</div>

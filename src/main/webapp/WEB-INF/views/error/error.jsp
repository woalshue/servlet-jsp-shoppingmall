<%--
  Created by IntelliJ IDEA.
  User: chosun-nhn23
  Date: 2026. 3. 19.
  Time: 16:50
  To change this template use File | Settings | File Templates.
--%>

<%@ page contentType="text/html;charset=UTF-8" isErrorPage="true" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<div class="container text-center mt-5">
    <h1 class="display-1 text-muted">${pageContext.errorData.statusCode}</h1>

    <c:choose>
        <c:when test="${pageContext.errorData.statusCode == 404}">
            <h4>페이지를 찾을 수 없습니다.</h4>
            <p class="text-muted">요청하신 페이지가 존재하지 않거나 이동되었습니다.</p>
        </c:when>
        <c:when test="${pageContext.errorData.statusCode == 403}">
            <h4>접근 권한이 없습니다.</h4>
            <p class="text-muted">해당 페이지에 접근할 권한이 없습니다.</p>
        </c:when>
        <c:otherwise>
            <h4>서버 오류가 발생했습니다.</h4>
            <p class="text-muted">일시적인 오류입니다. 잠시 후 다시 시도해주세요.</p>
        </c:otherwise>
    </c:choose>

    <%-- 예외 클래스 이름만 노출 (메시지/스택트레이스 제외) --%>
    <c:if test="${not empty pageContext.errorData.throwable}">
        <p class="text-muted small">
            오류 유형: ${pageContext.errorData.throwable.class.simpleName}
        </p>
    </c:if>

    <a href="/index" class="btn btn-primary mt-3">홈으로 돌아가기</a>
</div>
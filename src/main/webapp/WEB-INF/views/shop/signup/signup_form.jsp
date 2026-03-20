<%-- /WEB-INF/views/shop/signup/signup_form.jsp --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<div class="container mt-5">
    <div class="row justify-content-center">
        <div class="col-md-6">
            <div class="card">
                <div class="card-header bg-primary text-white">
                    <h4 class="mb-0">회원가입</h4>
                </div>
                <div class="card-body">
                    <form action="${pageContext.request.contextPath}/signupAction" method="post">
                        <div class="mb-3">
                            <label for="user_id" class="form-label">아이디</label>
                            <input type="text" class="form-control" id="user_id" name="user_id" required>
                            <div class="form-text">사용하실 아이디를 입력해주세요.</div>
                        </div>

                        <div class="mb-3">
                            <label for="user_name" class="form-label">이름</label>
                            <input type="text" class="form-control" id="user_name" name="user_name" required>
                        </div>

                        <div class="mb-3">
                            <label for="user_password" class="form-label">비밀번호</label>
                            <input type="password" class="form-control" id="user_password" name="user_password"
                                   required>
                        </div>

                        <div class="mb-3">
                            <label for="user_birth" class="form-label">생년월일</label>
                            <input type="text" class="form-control" id="user_birth" name="user_birth"
                                   placeholder="YYYYMMDD" required>
                            <div class="form-text">예: 19950101 (8자리 숫자만 입력)</div>
                        </div>

                        <div class="d-grid gap-2">
                            <button type="submit" class="btn btn-primary">가입하기</button>
                            <a href="${pageContext.request.contextPath}/login" class="btn btn-outline-secondary">로그인으로
                                돌아가기</a>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </div>
</div>

<c:if test="${param.error eq 'duplicate'}">
    <script>
        alert('이미 존재하는 아이디입니다.');
    </script>
</c:if>

<c:if test="${param.error eq 'invalid'}">
    <script>
        alert('모든 항목을 입력해주세요.');
    </script>
</c:if>
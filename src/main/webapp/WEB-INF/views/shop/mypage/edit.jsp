<%@ page contentType="text/html;charset=UTF-8" language="java" session="false" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<div class="container" style="max-width: 600px;">
  <h2 class="mb-4">내 정보 수정</h2>

  <form action="/mypage/edit" method="post">
    <input type="hidden" name="userId" value="${user.userId}">

    <div class="mb-3">
      <label class="form-label">아이디</label>
      <input type="text" class="form-control" value="${user.userId}" disabled>
    </div>
    <div class="mb-3">
      <label class="form-label">이름 *</label>
      <input type="text" name="userName" class="form-control" value="${user.userName}" required>
    </div>
    <div class="mb-3">
      <label class="form-label">비밀번호</label>
      <input type="password" name="userPassword" class="form-control" placeholder="변경할 비밀번호 입력 (미입력 시 유지)">
    </div>
    <div class="mb-3">
      <label class="form-label">생년월일</label>
      <input type="text" class="form-control" value="${user.userBirth}" disabled>
    </div>
    <div class="mb-3">
      <label class="form-label">보유 포인트</label>
      <input type="text" class="form-control" value="${user.userPoint}P" disabled>
    </div>
    <div class="mb-3">
      <label class="form-label">가입일</label>
      <input type="text" class="form-control" value="${user.createdAt.toString().substring(0, 19).replace('T', ' ')}" disabled>
    </div>

    <div class="d-flex gap-2 mt-4">
      <button type="submit" class="btn btn-primary">수정하기</button>
      <a href="/mypage/index" class="btn btn-outline-secondary">취소</a>
    </div>
  </form>

  <hr class="my-4">

  <%-- 회원탈퇴 --%>
  <form action="/mypage/delete" method="post"
        onsubmit="return confirm('정말 탈퇴하시겠습니까?');">
    <button type="submit" class="btn btn-outline-danger">회원탈퇴</button>
  </form>
</div>

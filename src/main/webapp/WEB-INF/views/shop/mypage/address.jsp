<%--
  Created by IntelliJ IDEA.
  User: changheecho
  Date: 3/14/26
  Time: 16:35
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" session="false" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<div class="container">
    <h2 class="mb-4">주소 관리</h2>

    <%-- 주소 목록 --%>
    <c:choose>
        <c:when test="${empty addressList}">
            <div class="alert alert-info">등록된 주소가 없습니다.</div>
        </c:when>
        <c:otherwise>
            <table class="table table-hover">
                <thead class="table-dark">
                <tr>
                    <th>주소</th>
                    <th>관리</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="address" items="${addressList}">
                    <tr>
                        <td>${address.addressName}</td>
                        <td class="d-flex gap-2">
                                <%-- 수정 버튼 --%>
                            <button type="button" class="btn btn-sm btn-outline-secondary"
                                    data-bs-toggle="modal"
                                    data-bs-target="#updateModal"
                                    data-address-id="${address.addressId}"
                                    data-address-name="${address.addressName}">
                                수정
                            </button>
                                <%-- 삭제 폼 --%>
                            <form action="/mypage/address/delete.do" method="post">
                                <input type="hidden" name="addressId" value="${address.addressId}">
                                <button type="submit" class="btn btn-sm btn-danger">삭제</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>

    <%-- 주소 등록 버튼 --%>
    <button type="button" class="btn btn-primary mt-3"
            data-bs-toggle="modal" data-bs-target="#saveModal">
        주소 추가
    </button>

    <%-- 등록 모달 --%>
    <div class="modal fade" id="saveModal" tabindex="-1">
        <div class="modal-dialog">
            <div class="modal-content">
                <div class="modal-header">
                    <h5 class="modal-title">주소 추가</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                </div>
                <form action="/mypage/address/save.do" method="post">
                    <div class="modal-body">
                        <input type="text" name="addressName" class="form-control" placeholder="주소를 입력해주세요." required>
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">취소</button>
                        <button type="submit" class="btn btn-primary">저장</button>
                    </div>
                </form>
            </div>
        </div>
    </div>

    <%-- 수정 모달 --%>
    <div class="modal fade" id="updateModal" tabindex="-1">
        <div class="modal-dialog">
            <div class="modal-content">
                <div class="modal-header">
                    <h5 class="modal-title">주소 수정</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                </div>
                <form action="/mypage/address/update.do" method="post">
                    <div class="modal-body">
                        <input type="hidden" name="addressId" id="updateAddressId">
                        <input type="text" name="addressName" id="updateAddressName"
                               class="form-control" placeholder="주소를 입력해주세요." required>
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">취소</button>
                        <button type="submit" class="btn btn-primary">수정</button>
                    </div>
                </form>
            </div>
        </div>
    </div>

    <%-- 수정 모달에 데이터 주입 --%>
    <script>
        document.getElementById('updateModal').addEventListener('show.bs.modal', function (e) {
            const button = e.relatedTarget;
            document.getElementById('updateAddressId').value = button.getAttribute('data-address-id');
            document.getElementById('updateAddressName').value = button.getAttribute('data-address-name');
        });
    </script>

    <a href="/mypage/index.do" class="btn btn-outline-secondary mt-3">마이페이지로</a>
</div>
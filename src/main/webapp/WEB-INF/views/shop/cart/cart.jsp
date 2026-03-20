<%--
  Created by IntelliJ IDEA.
  User: chosun-nhn23
  Date: 26. 3. 13.
  Time: 오후 4:37
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" session="false" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<div class="container">
    <h2 class="mb-4">장바구니</h2>

    <c:choose>
        <c:when test="${empty cartResponse.items}">
            <div class="alert alert-info">장바구니가 비어있습니다.</div>
            <a href="/index" class="btn btn-primary">쇼핑 계속하기</a>
        </c:when>
        <c:otherwise>
            <table class="table table-hover align-middle">
                <thead class="table-dark">
                <tr>
                    <th>상품명</th>
                    <th>단가</th>
                    <th>수량</th>
                    <th>합계</th>
                    <th>관리</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="item" items="${cartResponse.items}">
                    <tr>
                        <td>${item.productName}</td>
                        <td><fmt:formatNumber value="${item.price}" pattern="#,###"/>P</td>
                        <td>
                            <form action="/cart/update" method="post" class="d-flex align-items-center gap-2">
                                <input type="hidden" name="cartItemId" value="${item.cartItemId}">
                                <input type="number" name="quantity" value="${item.quantity}"
                                       min="1" class="form-control form-control-sm" style="width: 70px;">
                                <button type="submit" class="btn btn-sm btn-outline-secondary">변경</button>
                            </form>
                        </td>
                        <td><fmt:formatNumber value="${item.totalPrice}" pattern="#,###"/>P</td>
                        <td>
                            <form action="/cart/delete" method="post">
                                <input type="hidden" name="cartItemId" value="${item.cartItemId}">
                                <button type="submit" class="btn btn-sm btn-danger">삭제</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
                <tfoot>
                <tr class="table-secondary">
                    <td colspan="3" class="text-end fw-bold">총 합계</td>
                    <td colspan="2" class="fw-bold">
                        <fmt:formatNumber value="${cartResponse.grandTotal}" pattern="#,###"/>P
                    </td>
                </tr>
                </tfoot>
            </table>

            <div class="d-flex justify-content-between mt-3">
                <form action="/cart/clear" method="post">
                    <button type="submit" class="btn btn-outline-danger">장바구니 비우기</button>
                </form>
                <button type="button" class="btn btn-primary" data-bs-toggle="modal" data-bs-target="#orderModal">
                    주문하기
                </button>
            </div>

            <%-- 주문 모달 --%>
            <div class="modal fade" id="orderModal" tabindex="-1">
                <div class="modal-dialog">
                    <div class="modal-content">
                        <div class="modal-header">
                            <h5 class="modal-title">주문하기</h5>
                            <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                        </div>
                        <form action="/order" method="post">
                            <div class="modal-body">
                                <div class="mb-3">
                                    <label class="form-label">배송지 선택</label>
                                    <c:choose>
                                        <c:when test="${not empty userAddresses}">

                                            <select id="addressSelect" class="form-select mb-2">

                                                <option value="">저장된 주소 선택</option>
                                                <c:forEach var="address" items="${userAddresses}">
                                                    <option value="${address.addressName}">${address.addressName}</option>
                                                  </c:forEach>

                                            </select>
                                            <small class="text-muted">또는 직접 입력</small>
                                            <input type="text" id="directAddress" class="form-control mt-2"
                                                   placeholder="배송지를 직접 입력해주세요.">

                                            <input type="hidden" name="deliveryAddress" id="finalAddress">

                                            <script>
                                                document.querySelector('form[action="/order"]').addEventListener('submit', function () {
                                                    const direct = document.getElementById('directAddress').value.trim();
                                                    const select = document.getElementById('addressSelect').value;
                                                    document.getElementById('finalAddress').value = direct || select;
                                                });
                                            </script>
                                        </c:when>
                                    </c:choose>
                                </div>
                                <p class="text-muted">총 결제 포인트:
                                    <strong><fmt:formatNumber value="${cartResponse.grandTotal}"
                                                              pattern="#,###"/>P</strong>
                                </p>
                            </div>
                            <div class="modal-footer">
                                <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">취소</button>
                                <button type="submit" class="btn btn-primary">주문 확정</button>
                            </div>
                        </form>
                    </div>
                </div>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<c:if test="${param.error eq 'insufficientPoint'}">
    <script>
        alert('포인트가 부족합니다.');
    </script>
</c:if>

<c:if test="${param.error eq 'outOfStock'}">
    <script>
        alert('재고가 부족합니다.');
    </script>
</c:if>

<c:if test="${param.error eq 'orderFailed'}">
    <script>
        alert('주문 처리에 실패했습니다.');
    </script>
</c:if>


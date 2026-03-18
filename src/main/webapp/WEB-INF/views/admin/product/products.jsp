<%--
  Created by IntelliJ IDEA.
  User: changheecho
  Date: 3/15/26
  Time: 14:30
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" session="false" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<div class="container">
    <div class="d-flex justify-content-between align-items-center mb-4">
        <h2>상품 관리</h2>
        <a href="/admin/product/add.do" class="btn btn-primary">상품 등록</a>
    </div>

    <c:choose>
        <c:when test="${empty productPage.content}">
            <div class="alert alert-info">등록된 상품이 없습니다.</div>
        </c:when>
        <c:otherwise>
            <table class="table table-hover">
                <thead class="table-dark">
                <tr>
                    <th>번호</th>
                    <th>상품명</th>
                    <th>카테고리</th>
                    <th>가격</th>
                    <th>재고</th>
                    <th>공급업체</th>
                    <th>관리</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="product" items="${productPage.content}">
                    <tr>
                        <td>${product.productId}</td>
                        <td>${product.productName}</td>

                        <td>
                            <c:forEach var="category" items="${productCategoryMap[product.productId]}" varStatus="s">
                                <span class="badge bg-secondary">${category.name}</span>
                            </c:forEach>
                        </td>

                        <td><fmt:formatNumber value="${product.price}" pattern="#,###"/>P</td>
                        <td>${product.stock}</td>
                        <td>${product.vendor}</td>
                        <td class="d-flex gap-1">
                            <a href="/admin/product/edit.do?productId=${product.productId}"
                               class="btn btn-sm btn-outline-primary">수정</a>
                            <form action="/admin/product/delete.do" method="post">
                                <input type="hidden" name="productId" value="${product.productId}">
                                <button type="submit" class="btn btn-sm btn-danger">삭제</button>
                            </form>
                                <%-- 재고 수정 모달 --%>
                            <button type="button" class="btn btn-sm btn-outline-secondary"
                                    data-bs-toggle="modal"
                                    data-bs-target="#stockModal"
                                    data-product-id="${product.productId}"
                                    data-product-name="${product.productName}">
                                재고
                            </button>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>

            <%-- 페이징 --%>
            <nav>
                <ul class="pagination justify-content-center">
                    <c:if test="${productPage.currentPage > 1}">
                        <li class="page-item">
                            <a class="page-link" href="/admin/product.do?page=${productPage.currentPage - 1}">이전</a>
                        </li>
                    </c:if>
                    <c:forEach begin="1" end="${productPage.totalPage}" var="i">
                        <li class="page-item ${productPage.currentPage == i ? 'active' : ''}">
                            <a class="page-link" href="/admin/product.do?page=${i}">${i}</a>
                        </li>
                    </c:forEach>
                    <c:if test="${productPage.currentPage < productPage.totalPage}">
                        <li class="page-item">
                            <a class="page-link" href="/admin/product.do?page=${productPage.currentPage + 1}">다음</a>
                        </li>
                    </c:if>
                </ul>
            </nav>
        </c:otherwise>
    </c:choose>

    <%-- 재고 수정 모달 --%>
    <div class="modal fade" id="stockModal" tabindex="-1">
        <div class="modal-dialog">
            <div class="modal-content">
                <div class="modal-header">
                    <h5 class="modal-title">재고 수정</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                </div>
                <form action="/admin/product/stock.do" method="post">
                    <div class="modal-body">
                        <input type="hidden" name="productId" id="stockProductId">
                        <p id="stockProductName"></p>
                        <input type="number" name="quantity" class="form-control"
                               placeholder="추가할 재고 수량 입력 (감소는 음수)" required>
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">취소</button>
                        <button type="submit" class="btn btn-primary">수정</button>
                    </div>
                </form>
            </div>
        </div>
    </div>

    <script>
        document.getElementById('stockModal').addEventListener('show.bs.modal', function(e) {
            const button = e.relatedTarget;
            document.getElementById('stockProductId').value = button.getAttribute('data-product-id');
            document.getElementById('stockProductName').textContent = button.getAttribute('data-product-name');
        });
    </script>

    <a href="/admin/index.do" class="btn btn-outline-secondary mt-3">관리자 메인으로</a>
</div>
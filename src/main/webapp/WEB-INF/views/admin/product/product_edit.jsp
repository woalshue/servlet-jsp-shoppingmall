<%--
  Created by IntelliJ IDEA.
  User: changheecho
  Date: 3/15/26
  Time: 17:11
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" session="false" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<div class="container">
    <h2 class="mb-4">상품 수정</h2>

    <form action="/admin/product/edit.do" method="post">
        <input type="hidden" name="productId" value="${product.productId}">

        <div class="mb-3">
            <label class="form-label">상품명 *</label>
            <input type="text" name="productName" class="form-control" value="${product.productName}" required>
        </div>
        <div class="mb-3">
            <label class="form-label">설명</label>
            <textarea name="description" class="form-control" rows="3">${product.description}</textarea>
        </div>
        <div class="mb-3">
            <label class="form-label">가격 *</label>
            <input type="number" name="price" class="form-control" value="${product.price}" required>
        </div>
        <div class="mb-3">
            <label class="form-label">재고 *</label>
            <input type="number" name="stock" class="form-control" value="${product.stock}" required>
        </div>
        <div class="mb-3">
            <label class="form-label">썸네일 URL</label>
            <input type="text" name="thumbnail" class="form-control" value="${product.thumbnail}">
        </div>
        <div class="mb-3">
            <label class="form-label">공급업체 *</label>
            <input type="text" name="vendor" class="form-control" value="${product.vendor}" required>
        </div>

        <div class="mb-3">
            <label class="form-label">카테고리 * (최소 1개 선택)</label>
            <c:forEach var="category" items="${categoryList}">
                <div class="form-check">
                    <c:set var="isChecked" value="false"/>
                    <c:forEach var="productCategory" items="${productCategoryList}">
                        <c:if test="${productCategory.categoryId == category.categoryId}">
                            <c:set var="isChecked" value="true"/>
                        </c:if>
                    </c:forEach>
                    <input type="checkbox" class="form-check-input category-check"
                           name="categoryIds" value="${category.categoryId}"
                        ${isChecked ? 'checked' : ''}>
                    <label class="form-check-label">${category.name}</label>
                </div>
            </c:forEach>
        </div>

        <div class="mb-3">
            <label class="form-label">이미지 URL</label>
            <c:forEach var="image" items="${productImageList}">
                <c:if test="${image.imageUrl != 'no-image'}">
                    <input type="text" name="imageUrls" class="form-control mb-2" value="${image.imageUrl}">
                </c:if>
            </c:forEach>
            <input type="text" name="imageUrls" class="form-control" placeholder="새 이미지 URL 추가">
        </div>
        <div class="d-flex gap-2">
            <button type="submit" class="btn btn-primary" onclick="return validateCategory()">수정</button>
            <a href="/admin/product.do" class="btn btn-outline-secondary">취소</a>
        </div>

        <script>
            function validateCategory() {
                const checked = document.querySelectorAll('input[name="categoryIds"]:checked');
                if (checked.length === 0) {
                    alert('카테고리를 최소 1개 선택해주세요.');
                    return false;
                }
                if (checked.length > 3) {
                    alert('카테고리는 최대 3개까지 선택 가능합니다.');
                    return false;
                }
                return true;
            }
        </script>
    </form>
</div>

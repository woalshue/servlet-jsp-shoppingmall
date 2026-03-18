<%--
  Created by IntelliJ IDEA.
  User: changheecho
  Date: 3/15/26
  Time: 16:14
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" session="false" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<div class="container">
    <h2 class="mb-4">상품 등록</h2>

    <form action="/admin/product/add.do" method="post">
        <div class="mb-3">
            <label class="form-label">상품명 *</label>
            <input type="text" name="productName" class="form-control" required>
        </div>
        <div class="mb-3">
            <label class="form-label">설명</label>
            <textarea name="description" class="form-control" rows="3"></textarea>
        </div>
        <div class="mb-3">
            <label class="form-label">가격 *</label>
            <input type="number" name="price" class="form-control" required>
        </div>
        <div class="mb-3">
            <label class="form-label">재고 *</label>
            <input type="number" name="stock" class="form-control" required>
        </div>
        <div class="mb-3">
            <label class="form-label">썸네일 URL</label>
            <input type="text" name="thumbnail" class="form-control">
        </div>
        <div class="mb-3">
            <label class="form-label">공급업체 *</label>
            <input type="text" name="vendor" class="form-control" required>
        </div>
        <div class="mb-3">
            <label class="form-label">카테고리</label>
            <c:forEach var="category" items="${categoryList}">
                <div class="form-check">
                    <input type="checkbox" class="form-check-input"
                           name="categoryIds" value="${category.categoryId}">
                    <label class="form-check-label">${category.name}</label>
                </div>
            </c:forEach>
        </div>
        <div class="mb-3">
            <label class="form-label">이미지 URL</label>
            <input type="text" name="imageUrls" class="form-control mb-2" placeholder="이미지 URL 입력">
            <input type="text" name="imageUrls" class="form-control mb-2" placeholder="이미지 URL 입력">
            <input type="text" name="imageUrls" class="form-control" placeholder="이미지 URL 입력">
        </div>
        <div class="d-flex gap-2">
            <button type="submit" class="btn btn-primary" onclick="return validateCategory()">등록</button>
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

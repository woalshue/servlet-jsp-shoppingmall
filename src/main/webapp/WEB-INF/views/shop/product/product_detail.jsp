<%--
  Created by IntelliJ IDEA.
  User: changheecho
  Date: 3/14/26
  Time: 17:14
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" session="false" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<div class="container">
  <div class="row">
    <%-- 상품 이미지 --%>
    <div class="col-md-5">
      <c:choose>
        <c:when test="${not empty productImageList}">
          <img src="${productImageList[0].imageUrl}" class="img-fluid rounded" alt="${product.productName}">
        </c:when>
        <c:otherwise>
          <img src="/resources/no-image.png" class="img-fluid rounded" alt="no-image">
        </c:otherwise>
      </c:choose>
    </div>

    <%-- 상품 정보 --%>
    <div class="col-md-7">
      <h2>${product.productName}</h2>
      <p class="text-muted">${product.vendor}</p>
      <h4 class="text-primary">
        <fmt:formatNumber value="${product.price}" pattern="#,###"/>P
      </h4>
      <p>재고: ${product.stock}개</p>
      <hr>
      <p>${product.description}</p>

      <%-- 장바구니 담기 폼 --%>
      <form action="/cart.do" method="post" class="d-flex align-items-center gap-3 mt-3">
        <input type="hidden" name="productId" value="${product.productId}">
        <input type="number" name="quantity" value="1" min="1" max="${product.stock}"
               class="form-control" style="width: 80px;">
        <button type="submit" class="btn btn-primary">장바구니 담기</button>
      </form>
    </div>
  </div>
</div>

<%--
  Created by IntelliJ IDEA.
  User: changheecho
  Date: 3/14/26
  Time: 17:14
  To change this template use File | Settings | File Templates.
--%>
<%--<%@ page contentType="text/html;charset=UTF-8" language="java" session="false" trimDirectiveWhitespaces="true" %>--%>
<%--<%@ taglib prefix="c" uri="jakarta.tags.core" %>--%>
<%--<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>--%>

<%--<div class="container">--%>
<%--    <div class="row">--%>
<%--        &lt;%&ndash; 상품 이미지 &ndash;%&gt;--%>
<%--        &lt;%&ndash;    <div class="col-md-5">&ndash;%&gt;--%>
<%--        &lt;%&ndash;      <c:choose>&ndash;%&gt;--%>
<%--        &lt;%&ndash;        <c:when test="${not empty productImageList}">&ndash;%&gt;--%>
<%--        &lt;%&ndash;          <img src="${productImageList[0].imageUrl}" class="img-fluid rounded" alt="${product.productName}">&ndash;%&gt;--%>
<%--        &lt;%&ndash;        </c:when>&ndash;%&gt;--%>
<%--        &lt;%&ndash;        <c:otherwise>&ndash;%&gt;--%>
<%--        &lt;%&ndash;          <img src="/resources/no-image.png" class="img-fluid rounded" alt="no-image">&ndash;%&gt;--%>
<%--        &lt;%&ndash;        </c:otherwise>&ndash;%&gt;--%>
<%--        &lt;%&ndash;      </c:choose>&ndash;%&gt;--%>
<%--        &lt;%&ndash;    </div>&ndash;%&gt;--%>
<%--        --%>

<%--        &lt;%&ndash; 상품 정보 &ndash;%&gt;--%>
<%--        <div class="col-md-7">--%>
<%--            <h2>${product.productName}</h2>--%>
<%--            <p class="text-muted">${product.vendor}</p>--%>
<%--            <h4 class="text-primary">--%>
<%--                <fmt:formatNumber value="${product.price}" pattern="#,###"/>P--%>
<%--            </h4>--%>
<%--            <p>재고: ${product.stock}개</p>--%>
<%--            <hr>--%>
<%--            <p>${product.description}</p>--%>

<%--            &lt;%&ndash; 장바구니 담기 폼 &ndash;%&gt;--%>
<%--            <form action="/cart.do" method="post" class="d-flex align-items-center gap-3 mt-3">--%>
<%--                <input type="hidden" name="productId" value="${product.productId}">--%>
<%--                <input type="number" name="quantity" value="1" min="1" max="${product.stock}"--%>
<%--                       class="form-control" style="width: 80px;">--%>
<%--                <button type="submit" class="btn btn-primary">장바구니 담기</button>--%>
<%--            </form>--%>
<%--        </div>--%>
<%--    </div>--%>
<%--</div>--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" session="false" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<div class="container">
    <div class="row">
        <%-- 상품 이미지 캐러셀 --%>
        <div class="col-md-5">
            <c:choose>
                <c:when test="${not empty productImageList}">
                    <div id="productCarousel" class="carousel slide" data-bs-ride="carousel">
                        <div class="carousel-inner">
                            <c:forEach var="image" items="${productImageList}" varStatus="status">
                                <div class="carousel-item ${status.first ? 'active' : ''}">
                                    <img src="${image.imageUrl}" class="d-block w-100 img-fluid rounded"
                                         alt="${product.productName}" style="height: 400px; object-fit: cover;">
                                </div>
                            </c:forEach>
                        </div>

                        <c:if test="${productImageList.size() > 1}">
                            <button class="carousel-control-prev" type="button"
                                    data-bs-target="#productCarousel" data-bs-slide="prev">
                                <span class="carousel-control-prev-icon"></span>
                            </button>
                            <button class="carousel-control-next" type="button"
                                    data-bs-target="#productCarousel" data-bs-slide="next">
                                <span class="carousel-control-next-icon"></span>
                            </button>
                        </c:if>
                    </div>
                </c:when>
                <c:otherwise>
                    <img src="/resources/no-image.png" class="img-fluid rounded" alt="no-image">
                </c:otherwise>
            </c:choose>
        </div>

        <%-- 상품 정보 --%>
        <div class="col-md-7">
            <h2>${product.productName}</h2>

            <div class="mb-1">
                <c:forEach var="category" items="${productCategories}">
                    <span class="badge bg-secondary">${category.name}</span>
                </c:forEach>
            </div>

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
<%--
  Created by IntelliJ IDEA.
  User: changheecho
  Date: 3/15/26
  Time: 20:00
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" session="true" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!doctype html>
<html lang="ko">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.0.2/dist/css/bootstrap.min.css" rel="stylesheet"
          integrity="sha384-EVSTQN3/azprG1Anm3QDgpJLIm9Nao0Yz1ztcQTwFspd3yD65VohhpuuCOmLASjC" crossorigin="anonymous">
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.0.2/dist/js/bootstrap.bundle.min.js"
            integrity="sha384-MrcW6ZMFYlzcLA8Nl+NtUVF0sA7MsXsP1UyJoMp4YLEuNSfAP+JcXn/tWtIaxVXM"
            crossorigin="anonymous"></script>
    <title>관리자 페이지</title>
</head>
<body>

<div class="mainContainer">
    <header class="p-3 bg-danger text-white">
        <div class="container">
            <div class="d-flex flex-wrap align-items-center justify-content-center justify-content-lg-start">
                <a href="/admin/index.do" class="d-flex align-items-center mb-2 mb-lg-0 text-white text-decoration-none me-3">
                    <strong>관리자 페이지</strong>
                </a>

                <ul class="nav col-12 col-lg-auto me-lg-auto mb-2 justify-content-center mb-md-0">
                    <li><a href="/admin/product.do" class="nav-link px-2 text-white">상품 관리</a></li>
                    <li><a href="/admin/category.do" class="nav-link px-2 text-white">카테고리 관리</a></li>
                    <li><a href="/admin/order.do" class="nav-link px-2 text-white">주문 관리</a></li>
                    <li><a href="/admin/user.do" class="nav-link px-2 text-white">유저 관리</a></li>
                </ul>

                <div class="text-end">
                    <span class="text-white me-3">
                        <strong>${sessionScope.loginUser.userName}</strong>님
                    </span>
                    <a href="/index.do" class="btn btn-outline-light me-2">쇼핑몰</a>
                    <a href="/logout.do" class="btn btn-light">로그아웃</a>
                </div>
            </div>
        </div>
    </header>

    <main>
        <div class="py-5">
            <div class="container">
                <jsp:include page="${layout_content_holder}"/>
            </div>
        </div>
    </main>

    <footer class="text-muted py-3">
        <div class="container">
            <p class="mb-1">관리자 페이지 © nhnacademy.com</p>
        </div>
    </footer>
</div>

</body>
</html>
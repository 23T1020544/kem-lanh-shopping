<%@page contentType="text/html" pageEncoding="UTF-8"%>

<nav class="navbar navbar-expand-lg navbar-dark bg-dark">
  <div class="container-fluid">
    <a class="navbar-brand" href="${pageContext.request.contextPath}/admin">Admin - Kem Lạnh Shop</a>
    <div class="navbar-nav">
      <a class="nav-link" href="${pageContext.request.contextPath}/admin">Tổng quan</a>
      <a class="nav-link" href="${pageContext.request.contextPath}/admin/products">Sản phẩm</a>
      <a class="nav-link" href="${pageContext.request.contextPath}/admin/orders">Đơn hàng</a>
      <a class="nav-link" href="${pageContext.request.contextPath}/admin/coupons">Mã giảm giá</a>
      <a class="nav-link" href="${pageContext.request.contextPath}/admin/categories">Danh mục</a>
      <a class="nav-link" href="${pageContext.request.contextPath}/admin/users">Người dùng</a>
      <a class="nav-link" href="${pageContext.request.contextPath}/admin/contacts">Liên hệ</a>
      <a class="nav-link" href="${pageContext.request.contextPath}/home">Xem trang bán hàng</a>
      <a class="nav-link" href="${pageContext.request.contextPath}/logout">Đăng xuất (${username})</a>
    </div>
  </div>
</nav>

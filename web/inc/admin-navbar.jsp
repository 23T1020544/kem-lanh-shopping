<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="jakarta.tags.core" prefix="c" %>
<%@taglib uri="jakarta.tags.functions" prefix="fn" %>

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
      <a class="nav-link" href="${pageContext.request.contextPath}/admin/contacts">CSKH - Góp ý<c:if test="${newContactCount > 0}"> <span class="badge bg-danger">${newContactCount}</span></c:if></a>
      <a class="nav-link" href="${pageContext.request.contextPath}/notifications">&#128276; Thông báo<c:if test="${notifCount > 0}"> <span class="badge bg-danger">${notifCount}</span></c:if></a>
      <a class="nav-link" href="${pageContext.request.contextPath}/home">Xem trang bán hàng</a>
      <a class="nav-link" href="${pageContext.request.contextPath}/logout">Đăng xuất (${fn:escapeXml(username)})</a>
    </div>
  </div>
</nav>

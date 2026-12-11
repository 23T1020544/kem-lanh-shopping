<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="jakarta.tags.core" prefix="c" %>
<%@taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<%@taglib uri="jakarta.tags.functions" prefix="fn" %>
<section class="py-5">
  <div class="container-fluid">
    <h1 class="mb-4">Quản lý sản phẩm</h1>
    <a href="${pageContext.request.contextPath}/admin/products?action=add" class="btn btn-success mb-3">+ Thêm sản phẩm (Nhập)</a>
    <input type="text" class="form-control mb-3" placeholder="Tìm sản phẩm theo tên, danh mục..." data-table-search="adminProductTable"/>
    <table class="table table-bordered table-striped" id="adminProductTable">
      <thead><tr><th>ID</th><th>Ảnh</th><th>Tên kem</th><th>Danh mục</th><th>Giá</th><th>Số lượng</th><th>Trạng thái</th><th></th></tr></thead>
      <tbody>
      <c:forEach items="${lstProduct}" var="product">
        <tr>
          <td>${product.id}</td>
          <td><img src="${pageContext.request.contextPath}/assets/images/${fn:escapeXml(product.image)}" width="50"/></td>
          <td>${fn:escapeXml(product.name)}</td>
          <td>${product.id_category}</td>
          <td><fmt:formatNumber value="${product.price}" type="number"/> VNĐ</td>
          <td>${product.quantity}</td>
          <td>${product.status ? 'Đang bán' : 'Ngừng bán'}</td>
          <td>
            <a href="${pageContext.request.contextPath}/admin/products?action=edit&id=${product.id}" class="btn btn-sm btn-warning">Sửa</a>
            <a href="${pageContext.request.contextPath}/admin/products?action=delete&id=${product.id}" class="btn btn-sm btn-danger" onclick="return confirm('Xóa sản phẩm này?')">Xóa</a>
          </td>
        </tr>
      </c:forEach>
      </tbody>
    </table>
  </div>
</section>

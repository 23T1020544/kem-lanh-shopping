<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="jakarta.tags.core" prefix="c" %>
<%@taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<%@taglib uri="jakarta.tags.functions" prefix="fn" %>
<section class="py-5">
  <div class="container-fluid">
    <h1 class="mb-4">Quản lý sản phẩm</h1>
    <a href="${pageContext.request.contextPath}/admin/products?action=add" class="btn btn-success mb-3">+ Thêm sản phẩm (Nhập)</a>
    <c:if test="${sessionScope.msg_admin != null}">
    <div class="alert alert-info">${fn:escapeXml(sessionScope.msg_admin)}</div>
    <c:remove var="msg_admin" scope="session"/>
    </c:if>
    <div class="card p-3 mb-4">
      <h5>Nhập sản phẩm hàng loạt từ file CSV</h5>
      <p class="text-muted mb-2">Cột theo thứ tự: name, id_category, price, quantity, image, description, ingredients.
        <a href="${pageContext.request.contextPath}/assets/sample-products.csv" download>Tải file CSV mẫu</a></p>
      <form action="${pageContext.request.contextPath}/admin/products?action=import&_csrf=${sessionScope.csrfToken}" method="post" enctype="multipart/form-data" class="d-flex gap-2 flex-wrap">
        <input type="file" name="csvFile" accept=".csv" required class="form-control" style="max-width:380px"/>
        <button type="submit" class="btn btn-primary">Nhập CSV</button>
      </form>
    </div>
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

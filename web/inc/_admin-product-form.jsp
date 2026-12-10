<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="jakarta.tags.core" prefix="c" %>
<section class="py-5">
  <div class="container">
    <h1 class="mb-4">${product == null ? 'Thêm sản phẩm (Nhập)' : 'Sửa sản phẩm'}</h1>
    <c:if test="${error_product != null}">
    <div class="alert alert-danger">${error_product}</div>
    </c:if>
    <form action="${pageContext.request.contextPath}/admin/products" method="post" onsubmit="return validateProduct(this)">
      <input type="hidden" name="id" value="${product.id}"/>
      <div class="mb-3">
        <label class="form-label">Tên sản phẩm *</label>
        <input type="text" name="name" value="${product.name}" required minlength="2" class="form-control"/>
      </div>
      <div class="mb-3">
        <label class="form-label">Danh mục *</label>
        <select name="id_category" required class="form-select">
          <c:forEach items="${lstCategory}" var="category">
            <option value="${category.id}" ${category.id == product.id_category ? 'selected' : ''}>${category.name}</option>
          </c:forEach>
        </select>
      </div>
      <div class="mb-3">
        <label class="form-label">Tên file ảnh (trong assets/images)</label>
        <input type="text" name="image" value="${product.image}" class="form-control" placeholder="kem-que-1.jpg"/>
      </div>
      <div class="mb-3">
        <label class="form-label">Giá (VNĐ) *</label>
        <input type="number" name="price" value="${product.price}" required min="1000" step="500" class="form-control"/>
      </div>
      <div class="mb-3">
        <label class="form-label">Số lượng *</label>
        <input type="number" name="quantity" value="${product.quantity}" required min="0" class="form-control"/>
      </div>
      <div class="mb-3">
        <label class="form-label">Mô tả</label>
        <textarea name="description" class="form-control" rows="3">${product.description}</textarea>
      </div>
      <div class="mb-3">
        <label class="form-label">Nguyên liệu</label>
        <textarea name="ingredients" class="form-control" rows="2" placeholder="Ví dụ: Sữa tươi, kem sữa, socola, đường">${product.ingredients}</textarea>
      </div>
      <div class="form-check mb-3">
        <input class="form-check-input" type="checkbox" name="status" id="status" ${product == null || product.status ? 'checked' : ''}/>
        <label class="form-check-label" for="status">Đang bán</label>
      </div>
      <button type="submit" class="btn btn-primary">Lưu sản phẩm</button>
      <a href="${pageContext.request.contextPath}/admin/products" class="btn btn-outline-secondary">Quay lại</a>
    </form>
  </div>
</section>

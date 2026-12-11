<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="jakarta.tags.core" prefix="c" %>
<%@taglib uri="jakarta.tags.functions" prefix="fn" %>
<section class="py-5">
  <div class="container">
    <h1 class="mb-4">${product == null ? 'Thêm sản phẩm (Nhập)' : 'Sửa sản phẩm'}</h1>
    <c:if test="${error_product != null}">
    <div class="alert alert-danger">${fn:escapeXml(error_product)}</div>
    </c:if>
    <form action="${pageContext.request.contextPath}/admin/products?_csrf=${sessionScope.csrfToken}" method="post" enctype="multipart/form-data" onsubmit="return validateProduct(this)">
      <input type="hidden" name="id" value="${product.id}"/>
      <div class="mb-3">
        <label class="form-label">Tên sản phẩm *</label>
        <input type="text" name="name" value="${fn:escapeXml(product.name)}" required minlength="2" class="form-control"/>
      </div>
      <div class="mb-3">
        <label class="form-label">Danh mục *</label>
        <select name="id_category" required class="form-select">
          <c:forEach items="${lstCategory}" var="category">
            <option value="${category.id}" ${category.id == product.id_category ? 'selected' : ''}>${fn:escapeXml(category.name)}</option>
          </c:forEach>
        </select>
      </div>
      <div class="mb-3">
        <label class="form-label">Ảnh sản phẩm</label>
        <c:if test="${product != null && product.image != null}">
        <div class="mb-2"><img src="${pageContext.request.contextPath}/assets/images/${fn:escapeXml(product.image)}" width="110" class="rounded border" alt="${fn:escapeXml(product.name)}"/></div>
        </c:if>
        <input type="file" name="imageFile" accept=".jpg,.jpeg,.png,.webp,.gif" class="form-control"/>
        <div class="form-text">Chọn ảnh từ máy (jpg/png/webp/gif, tối đa 2MB) để tải lên, hoặc để trống và điền tên file ảnh có sẵn bên dưới.</div>
      </div>
      <div class="mb-3">
        <label class="form-label">Tên file ảnh có sẵn (trong assets/images)</label>
        <input type="text" name="image" value="${fn:escapeXml(product.image)}" class="form-control" placeholder="kem-que-1.jpg"/>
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
        <textarea name="description" class="form-control" rows="3">${fn:escapeXml(product.description)}</textarea>
      </div>
      <div class="mb-3">
        <label class="form-label">Nguyên liệu</label>
        <textarea name="ingredients" class="form-control" rows="2" placeholder="Ví dụ: Sữa tươi, kem sữa, socola, đường">${fn:escapeXml(product.ingredients)}</textarea>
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

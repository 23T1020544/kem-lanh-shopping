<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="jakarta.tags.core" prefix="c" %>
<%@taglib uri="jakarta.tags.functions" prefix="fn" %>
<section class="py-5">
  <div class="container">
    <h1 class="mb-4">Quản lý danh mục</h1>
    <c:if test="${sessionScope.msg_admin != null}">
    <div class="alert alert-success">${fn:escapeXml(sessionScope.msg_admin)}</div>
    <c:remove var="msg_admin" scope="session"/>
    </c:if>
    <c:if test="${sessionScope.error_admin != null}">
    <div class="alert alert-danger">${fn:escapeXml(sessionScope.error_admin)}</div>
    <c:remove var="error_admin" scope="session"/>
    </c:if>
    <div class="card p-3 mb-4">
      <h5>Thêm danh mục mới</h5>
      <form action="categories" method="post" class="row g-2"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"/>
        <input type="hidden" name="action" value="add"/>
        <div class="col-md-8"><input type="text" name="name" class="form-control" placeholder="Tên danh mục, vd: Kem dừa" required minlength="2"/></div>
        <div class="col-md-4"><button type="submit" class="btn btn-primary w-100">Thêm danh mục</button></div>
      </form>
    </div>
    <input type="text" class="form-control mb-3" placeholder="Tìm danh mục theo tên..." data-table-search="adminCategoryTable"/>
    <table class="table table-bordered align-middle" id="adminCategoryTable">
      <thead><tr><th>#</th><th>Tên danh mục</th><th>Sửa tên</th><th></th></tr></thead>
      <tbody>
      <c:forEach items="${lstCategory}" var="cat">
        <tr>
          <td>${cat.id}</td>
          <td><strong>${fn:escapeXml(cat.name)}</strong></td>
          <td>
            <form action="categories" method="post" class="d-flex gap-2"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"/>
              <input type="hidden" name="action" value="update"/>
              <input type="hidden" name="id" value="${cat.id}"/>
              <input type="text" name="name" value="${fn:escapeXml(cat.name)}" class="form-control" required minlength="2"/>
              <button type="submit" class="btn btn-outline-primary">Lưu</button>
            </form>
          </td>
          <td>
            <form action="categories" method="post" onsubmit="return confirm('Xóa danh mục này? Chỉ xóa được khi danh mục không còn sản phẩm nào.')"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"/>
              <input type="hidden" name="action" value="delete"/>
              <input type="hidden" name="id" value="${cat.id}"/>
              <button type="submit" class="btn btn-outline-danger">Xóa</button>
            </form>
          </td>
        </tr>
      </c:forEach>
      </tbody>
    </table>
  </div>
</section>

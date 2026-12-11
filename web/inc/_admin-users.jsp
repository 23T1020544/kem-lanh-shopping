<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="jakarta.tags.core" prefix="c" %>
<%@taglib uri="jakarta.tags.functions" prefix="fn" %>
<section class="py-5">
  <div class="container">
    <h1 class="mb-4">Quản lý người dùng</h1>
    <c:if test="${sessionScope.msg_admin != null}">
    <div class="alert alert-success">${fn:escapeXml(sessionScope.msg_admin)}</div>
    <c:remove var="msg_admin" scope="session"/>
    </c:if>
    <c:if test="${sessionScope.error_admin != null}">
    <div class="alert alert-danger">${fn:escapeXml(sessionScope.error_admin)}</div>
    <c:remove var="error_admin" scope="session"/>
    </c:if>
    <input type="text" class="form-control mb-3" placeholder="Tìm người dùng theo tên, email, số điện thoại..." data-table-search="adminUserTable"/>
    <table class="table table-bordered align-middle" id="adminUserTable">
      <thead><tr><th>#</th><th>Họ tên</th><th>Email</th><th>Số điện thoại</th><th>Vai trò</th><th>Trạng thái</th><th></th></tr></thead>
      <tbody>
      <c:forEach items="${lstUser}" var="u">
        <tr>
          <td>${u.id}</td>
          <td>${fn:escapeXml(u.name)}</td>
          <td>${fn:escapeXml(u.email)}</td>
          <td>${fn:escapeXml(u.phone)}</td>
          <td>${u.role == 'admin' ? 'Quản trị viên' : 'Khách hàng'}</td>
          <td><c:if test="${u.status}"><span class="badge bg-success">Đang hoạt động</span></c:if><c:if test="${!u.status}"><span class="badge bg-danger">Đã khóa</span></c:if></td>
          <td>
            <c:if test="${u.role != 'admin'}">
            <form action="users" method="post" onsubmit="return confirm('Bạn chắc chắn muốn ${u.status ? 'khóa' : 'mở khóa'} tài khoản này?')"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"/>
              <input type="hidden" name="action" value="toggle"/>
              <input type="hidden" name="id" value="${u.id}"/>
              <button type="submit" class="btn btn-sm ${u.status ? 'btn-outline-danger' : 'btn-outline-success'}">${u.status ? 'Khóa' : 'Mở khóa'}</button>
            </form>
            </c:if>
          </td>
        </tr>
      </c:forEach>
      </tbody>
    </table>
    <p class="text-muted">Tài khoản bị khóa sẽ không đăng nhập được. Tài khoản quản trị viên không thể bị khóa.</p>
  </div>
</section>

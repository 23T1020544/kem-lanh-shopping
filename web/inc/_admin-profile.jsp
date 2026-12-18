<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="jakarta.tags.core" prefix="c" %>
<%@taglib uri="jakarta.tags.functions" prefix="fn" %>
<section class="py-4">
  <div class="container">
    <h1 class="mb-4">Hồ sơ quản trị viên</h1>
    <c:if test="${msg_profile != null}">
    <div class="alert alert-success">${fn:escapeXml(msg_profile)}</div>
    </c:if>
    <c:if test="${error_profile != null}">
    <div class="alert alert-danger">${fn:escapeXml(error_profile)}</div>
    </c:if>
    <div class="row">
      <div class="col-md-6">
        <div class="card p-4 mb-4">
          <h4 class="mb-3">Thông tin tài khoản quản trị</h4>
          <form action="${pageContext.request.contextPath}/admin/profile" method="post"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"/>
            <div class="mb-3">
              <label class="form-label">Email (không đổi được)</label>
              <input type="email" value="${fn:escapeXml(user.email)}" class="form-control" readonly/>
            </div>
            <div class="mb-3">
              <label class="form-label">Vai trò</label>
              <input type="text" value="Quản trị viên" class="form-control" readonly/>
            </div>
            <div class="mb-3">
              <label class="form-label">Họ tên *</label>
              <input type="text" name="name" value="${fn:escapeXml(user.name)}" required minlength="2" class="form-control"/>
            </div>
            <div class="mb-3">
              <label class="form-label">Số điện thoại *</label>
              <input type="tel" name="phone" value="${fn:escapeXml(user.phone)}" required pattern="0[0-9]{9}" title="Số điện thoại gồm 10 chữ số, bắt đầu bằng 0" class="form-control"/>
            </div>
            <div class="mb-3">
              <label class="form-label">Địa chỉ liên hệ</label>
              <textarea name="address" class="form-control" rows="3" placeholder="Số nhà, đường, phường/xã, quận/huyện, tỉnh/thành phố">${fn:escapeXml(user.address)}</textarea>
            </div>
            <button type="submit" class="btn btn-primary">Lưu thông tin</button>
          </form>
        </div>
      </div>
      <div class="col-md-6">
        <div class="card p-4 mb-4">
          <h4 class="mb-3">Đổi mật khẩu</h4>
          <form action="${pageContext.request.contextPath}/admin/profile" method="post"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"/>
            <input type="hidden" name="action" value="password"/>
            <div class="mb-3">
              <label class="form-label">Mật khẩu hiện tại *</label>
              <input type="password" name="old_password" required class="form-control"/>
            </div>
            <div class="mb-3">
              <label class="form-label">Mật khẩu mới *</label>
              <input type="password" name="new_password" required minlength="6" class="form-control"/>
            </div>
            <div class="mb-3">
              <label class="form-label">Nhập lại mật khẩu mới *</label>
              <input type="password" name="confirm" required minlength="6" class="form-control"/>
            </div>
            <button type="submit" class="btn btn-outline-primary">Đổi mật khẩu</button>
          </form>
        </div>
      </div>
    </div>
  </div>
</section>

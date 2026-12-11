<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="jakarta.tags.core" prefix="c" %>
<%@taglib uri="jakarta.tags.functions" prefix="fn" %>
<section class="py-5">
  <div class="container">
    <div class="row justify-content-center">
      <div class="col-md-6">
        <h1 class="mb-4">Quên mật khẩu</h1>
        <p class="text-muted">Nhập đúng email và số điện thoại đã dùng khi đăng ký, bạn sẽ đặt lại được mật khẩu mới ngay.</p>
        <c:if test="${error_forgot != null}">
        <div class="alert alert-danger">${fn:escapeXml(error_forgot)}</div>
        </c:if>
        <form action="forgot-password" method="post"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"/>
          <div class="mb-3">
            <label class="form-label">Email đã đăng ký *</label>
            <input type="email" name="email" required class="form-control" placeholder="vd: khach@gmail.com"/>
          </div>
          <div class="mb-3">
            <label class="form-label">Số điện thoại đã đăng ký *</label>
            <input type="tel" name="phone" required pattern="0[0-9]{9}" title="Số điện thoại gồm 10 chữ số, bắt đầu bằng 0" class="form-control" placeholder="vd: 0912345678"/>
          </div>
          <div class="mb-3">
            <label class="form-label">Mật khẩu mới *</label>
            <input type="password" name="password" required minlength="6" class="form-control"/>
          </div>
          <div class="mb-3">
            <label class="form-label">Nhập lại mật khẩu mới *</label>
            <input type="password" name="confirm" required minlength="6" class="form-control"/>
          </div>
          <button type="submit" class="btn btn-primary btn-lg">Đặt lại mật khẩu</button>
          <a href="login" class="btn btn-outline-secondary btn-lg">Quay lại đăng nhập</a>
        </form>
      </div>
    </div>
  </div>
</section>

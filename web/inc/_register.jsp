<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="jakarta.tags.core" prefix="c" %>
<%@taglib uri="jakarta.tags.functions" prefix="fn" %>
<section class="py-5">
  <div class="container">
    <div class="row justify-content-center">
      <div class="col-md-8 col-lg-6">
        <h1 class="mb-4">Đăng ký tài khoản</h1>
        <c:if test="${error_register != null}">
        <div class="alert alert-danger">${fn:escapeXml(error_register)}</div>
        </c:if>
        <form action="register" method="post" onsubmit="return validateRegister(this)"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"/>
          <div class="mb-3">
            <label class="form-label">Họ và tên *</label>
            <input type="text" name="name" value="${fn:escapeXml(name)}" required minlength="2" class="form-control" placeholder="Ví dụ: Nguyễn Văn An"/>
          </div>
          <div class="mb-3">
            <label class="form-label">Email *</label>
            <input type="email" name="email" value="${fn:escapeXml(email)}" required class="form-control" placeholder="vidu@gmail.com"/>
          </div>
          <div class="mb-3">
            <label class="form-label">Số điện thoại *</label>
            <input type="tel" name="phone" value="${fn:escapeXml(phone)}" required pattern="0[0-9]{9}" title="Số điện thoại gồm 10 chữ số, bắt đầu bằng 0" class="form-control" placeholder="09xxxxxxxx"/>
          </div>
          <div class="mb-3">
            <label class="form-label">Mật khẩu *</label>
            <input type="password" name="password" required minlength="6" class="form-control" placeholder="Ít nhất 6 ký tự"/>
          </div>
          <div class="mb-3">
            <label class="form-label">Nhập lại mật khẩu *</label>
            <input type="password" name="confirm_password" required minlength="6" class="form-control"/>
          </div>
          <button type="submit" class="btn btn-primary btn-lg">Đăng ký</button>
          <p class="small fw-bold mt-2 pt-1 mb-0">Đã có tài khoản? <a href="login" class="link-danger">Đăng nhập</a></p>
        </form>
      </div>
    </div>
  </div>
</section>

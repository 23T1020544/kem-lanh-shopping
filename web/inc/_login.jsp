<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="jakarta.tags.core" prefix="c" %>
<%@taglib uri="jakarta.tags.functions" prefix="fn" %>
<section class="auth-section">
  <div class="container">
    <div class="row d-flex justify-content-center align-items-center">
      <div class="col-md-9 col-lg-6 col-xl-5">
        <img src="${pageContext.request.contextPath}/assets/images/kem-oc-que-1.jpg" class="img-fluid auth-img" alt="Kem Lanh Shop">
      </div>
      <div class="col-md-8 col-lg-6 col-xl-4 offset-xl-1">
        <form action="login" method="post" onsubmit="return validateLogin(this)"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"/>
            <h1 style="padding: 30px 0 30px 0">Thông tin đăng nhập</h1>
            <c:if test="${error_login != null}">
            <div class="link-danger">${fn:escapeXml(error_login)}</div>
            </c:if>
            <c:if test="${success_register != null}">
            <div class="text-success">${fn:escapeXml(success_register)}</div>
            </c:if>
          <div class="form-outline mb-4">
            <input type="text" name="emailphone" required class="form-control form-control-lg"
              placeholder="Nhập email hoặc số điện thoại" />
          </div>
          <div class="form-outline mb-3">
            <input type="password" name="password" required minlength="6" class="form-control form-control-lg"
              placeholder="Nhập mật khẩu" />
          </div>
          <div class="text-center text-lg-start mt-4 pt-2">
            <button type="submit" class="btn btn-primary btn-lg"
              style="padding-left: 2.5rem; padding-right: 2.5rem;">Đăng nhập</button>
            <p class="small fw-bold mt-2 pt-1 mb-0">Chưa có tài khoản? <a href="register" class="link-danger">Đăng ký</a></p>
            <p class="small mt-1 mb-0"><a href="forgot-password" class="link-danger">Quên mật khẩu?</a></p>
            <p class="small mt-2">Tài khoản mẫu - Admin: admin@kemlanh.vn / admin123 &nbsp;|&nbsp; Khách: khach3@gmail.com / 123456</p>
          </div>
        </form>
      </div>
    </div>
  </div>
</section>

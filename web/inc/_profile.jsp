<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="jakarta.tags.core" prefix="c" %>
<section class="py-5">
  <div class="container">
    <h1 class="mb-4">Tài khoản của tôi</h1>
    <c:if test="${msg_profile != null}">
    <div class="alert alert-success">${msg_profile}</div>
    </c:if>
    <c:if test="${error_profile != null}">
    <div class="alert alert-danger">${error_profile}</div>
    </c:if>
    <div class="row">
      <div class="col-md-6">
        <div class="card p-4 mb-4">
          <h4 class="mb-3">Thông tin cá nhân</h4>
          <form action="profile" method="post">
            <div class="mb-3">
              <label class="form-label">Email (không đổi được)</label>
              <input type="email" value="${user.email}" class="form-control" readonly/>
            </div>
            <div class="mb-3">
              <label class="form-label">Họ tên *</label>
              <input type="text" name="name" value="${user.name}" required minlength="2" class="form-control"/>
            </div>
            <div class="mb-3">
              <label class="form-label">Số điện thoại *</label>
              <input type="tel" name="phone" value="${user.phone}" required pattern="0[0-9]{9}" title="Số điện thoại gồm 10 chữ số, bắt đầu bằng 0" class="form-control"/>
            </div>
            <div class="mb-3">
              <label class="form-label">Địa chỉ giao hàng mặc định</label>
              <textarea name="address" class="form-control" rows="3" placeholder="Số nhà, đường, phường/xã, quận/huyện, tỉnh/thành phố">${user.address}</textarea>
              <div class="form-text">Lưu sẵn địa chỉ này thì lần sau thanh toán shop tự điền cho bạn.</div>
            </div>
            <button type="submit" class="btn btn-primary">Lưu thông tin</button>
          </form>
        </div>
      </div>
      <div class="col-md-6">
        <div class="card p-4 mb-4">
          <h4 class="mb-3">Đổi mật khẩu</h4>
          <form action="profile" method="post">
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
        <div class="card p-4">
          <h4 class="mb-3">Lối tắt</h4>
          <a href="orders" class="btn btn-outline-secondary mb-2">Đơn hàng của tôi</a>
          <a href="wishlist" class="btn btn-outline-secondary mb-2">Sản phẩm yêu thích</a>
          <a href="cart" class="btn btn-outline-secondary">Giỏ hàng</a>
        </div>
      </div>
    </div>
  </div>
</section>

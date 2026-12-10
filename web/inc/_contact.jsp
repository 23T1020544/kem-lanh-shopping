<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="jakarta.tags.core" prefix="c" %>
<section class="py-5">
  <div class="container">
    <h1 class="mb-4">Liên hệ với Kem Lạnh Shop</h1>
    <div class="row">
      <div class="col-md-5">
        <div class="card p-4 mb-4">
          <h5>Thông tin cửa hàng</h5>
          <p class="mb-1">Địa chỉ: 77 Nguyễn Huệ, TP. Huế</p>
          <p class="mb-1">Hotline: 0901 000 001</p>
          <p class="mb-1">Email: hotro@kemlanh.vn</p>
          <p class="mb-0">Mở cửa: 8h00 - 22h00 hằng ngày</p>
        </div>
        <div class="card p-4">
          <h5>Đặt số lượng lớn</h5>
          <p class="mb-0">Quý khách cần đặt kem cho tiệc, sự kiện hoặc công ty, cứ để lại lời nhắn bên cạnh, shop sẽ liên hệ báo giá ưu đãi.</p>
        </div>
      </div>
      <div class="col-md-7">
        <c:if test="${msg_contact != null}">
        <div class="alert alert-success">${msg_contact}</div>
        </c:if>
        <c:if test="${error_contact != null}">
        <div class="alert alert-danger">${error_contact}</div>
        </c:if>
        <form action="contact" method="post">
          <div class="mb-3">
            <label class="form-label">Họ tên *</label>
            <input type="text" name="name" value="${user != null ? user.name : ''}" required minlength="2" class="form-control"/>
          </div>
          <div class="mb-3">
            <label class="form-label">Email *</label>
            <input type="email" name="email" value="${user != null ? user.email : ''}" required class="form-control"/>
          </div>
          <div class="mb-3">
            <label class="form-label">Số điện thoại</label>
            <input type="tel" name="phone" value="${user != null ? user.phone : ''}" pattern="0[0-9]{9}" title="Số điện thoại gồm 10 chữ số, bắt đầu bằng 0" class="form-control"/>
          </div>
          <div class="mb-3">
            <label class="form-label">Nội dung liên hệ *</label>
            <textarea name="message" required minlength="10" rows="5" class="form-control" placeholder="Bạn cần shop hỗ trợ gì?"></textarea>
          </div>
          <button type="submit" class="btn btn-primary btn-lg">Gửi liên hệ</button>
        </form>
      </div>
    </div>
  </div>
</section>

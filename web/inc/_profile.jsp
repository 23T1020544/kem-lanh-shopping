<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="jakarta.tags.core" prefix="c" %>
<%@taglib uri="jakarta.tags.functions" prefix="fn" %>
<section class="py-5">
  <div class="container">
    <h1 class="mb-4">Tài khoản của tôi</h1>
    <c:if test="${msg_profile != null}">
    <div class="alert alert-success">${msg_profile}</div>
    </c:if>
    <c:if test="${error_profile != null}">
    <div class="alert alert-danger">${fn:escapeXml(error_profile)}</div>
    </c:if>
    <div class="row">
      <div class="col-md-6">
        <div class="card p-4 mb-4">
          <h4 class="mb-3">Thông tin cá nhân</h4>
          <form action="profile" method="post"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"/>
            <div class="mb-3">
              <label class="form-label">Email (không đổi được)</label>
              <input type="email" value="${fn:escapeXml(user.email)}" class="form-control" readonly/>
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
              <label class="form-label">Địa chỉ giao hàng mặc định</label>
              <textarea name="address" class="form-control" rows="3" placeholder="Số nhà, đường, phường/xã, quận/huyện, tỉnh/thành phố">${fn:escapeXml(user.address)}</textarea>
              <div class="form-text">Lưu sẵn địa chỉ này thì lần sau thanh toán shop tự điền cho bạn.</div>
            </div>
            <button type="submit" class="btn btn-primary">Lưu thông tin</button>
          </form>
        </div>
      </div>
      <div class="col-md-6">
        <div class="card p-4 mb-4">
          <h4 class="mb-3">Đổi mật khẩu</h4>
          <form action="profile" method="post"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"/>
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


    <div class="card p-4 mt-4">
      <h4 class="mb-2">Điểm tích lũy thành viên: <span class="text-danger">${pointsBalance} điểm</span></h4>
      <p class="text-muted">Đơn hoàn thành được cộng 1 điểm mỗi 10.000đ. Dùng điểm khi thanh toán: 1 điểm = 1.000đ, tối đa 50% tiền hàng.</p>
      <c:if test="${empty lstPointTx}">
        <p class="text-muted mb-0">Chưa có lịch sử điểm. Hoàn thành đơn hàng đầu tiên để bắt đầu tích điểm nhé!</p>
      </c:if>
      <c:if test="${not empty lstPointTx}">
      <table class="table table-sm align-middle mb-0">
        <thead><tr><th>Thời gian</th><th>Loại</th><th>Điểm</th><th>Nội dung</th></tr></thead>
        <tbody>
        <c:forEach items="${lstPointTx}" var="tx">
          <tr>
            <td>${tx.created_at}</td>
            <td>${tx.typeLabel}</td>
            <td class="${tx.points >= 0 ? 'text-success fw-bold' : 'text-danger fw-bold'}">${tx.points >= 0 ? '+' : ''}${tx.points}</td>
            <td>${fn:escapeXml(tx.note)}</td>
          </tr>
        </c:forEach>
        </tbody>
      </table>
      </c:if>
    </div>
    <div class="card p-4 mt-4">
      <h4 class="mb-3">Góp ý của tôi</h4>
      <c:if test="${empty lstMyContact}">
        <p class="text-muted mb-0">Bạn chưa gửi góp ý nào. <a href="contact">Gửi góp ý cho shop</a> để shop phục vụ tốt hơn nhé!</p>
      </c:if>
      <c:forEach items="${lstMyContact}" var="ct">
        <div class="border rounded p-3 mb-3">
          <div class="d-flex flex-wrap justify-content-between">
            <div>
              <span class="badge ${ct.type == 'KHIEU_NAI' ? 'bg-danger' : ct.type == 'GOP_Y' ? 'bg-success' : ct.type == 'DON_HANG' ? 'bg-warning text-dark' : 'bg-secondary'}">${ct.typeLabel}</span>
              <span class="badge ${ct.status == 'MOI' ? 'bg-danger' : ct.status == 'DANG_XU_LY' ? 'bg-warning text-dark' : 'bg-success'}">${ct.statusLabel}</span>
              <c:if test="${ct.id_order != null}"><span class="badge bg-info text-dark">Đơn #${ct.id_order}</span></c:if>
            </div>
            <small class="text-muted">${ct.created_at}</small>
          </div>
          <p class="mt-2 mb-1">${fn:escapeXml(ct.message)}</p>
          <c:if test="${ct.reply != null}">
            <div class="alert alert-success py-2 mb-0 mt-2"><strong>Shop phản hồi:</strong> ${fn:escapeXml(ct.reply)}</div>
          </c:if>
        </div>
      </c:forEach>
      <a href="contact" class="btn btn-outline-primary btn-sm align-self-start">Gửi góp ý mới</a>
    </div>
  </div>
</section>

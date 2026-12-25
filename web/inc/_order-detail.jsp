<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="jakarta.tags.core" prefix="c" %>
<%@taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<%@taglib uri="jakarta.tags.functions" prefix="fn" %>
<section class="py-5">
  <div class="container">
    <h1 class="mb-4">Chi tiết đơn hàng #${order.id}</h1>
    <p>Người nhận: <strong>${fn:escapeXml(order.customer_name)}</strong> - ${fn:escapeXml(order.phone)}</p>
    <p>Địa chỉ: ${fn:escapeXml(order.address)}</p>
    <p>Ngày đặt: ${order.created_at} - Trạng thái: <strong>${order.status_label}</strong></p>
    <p>Thanh toán: ${order.payment_method_label} / ${order.payment_status_label}<c:if test="${order.online_paid}"> - <span class="text-success fw-bold">Đã xác nhận tự động</span></c:if></p>
    <c:choose>
      <c:when test="${order.status == 'CANCELLED'}">
        <div class="alert alert-danger">Đơn hàng này đã bị hủy.</div>
      </c:when>
      <c:otherwise>
        <c:set var="step" value="${order.status == 'PENDING' ? 1 : order.status == 'CONFIRMED' ? 2 : order.status == 'SHIPPING' ? 3 : 4}"/>
        <div class="card p-3 mb-4">
          <div class="progress mb-2" style="height:10px">
            <div class="progress-bar" role="progressbar" style="width:${(step - 1) * 33.34}%;background-color:#d6336c"></div>
          </div>
          <div class="d-flex justify-content-between text-center">
            <div style="flex:1" class="${step >= 1 ? 'fw-bold' : 'text-muted'}">1. Chờ xác nhận</div>
            <div style="flex:1" class="${step >= 2 ? 'fw-bold' : 'text-muted'}">2. Đã xác nhận<c:if test="${order.online_paid}"> tự động</c:if></div>
            <div style="flex:1" class="${step >= 3 ? 'fw-bold' : 'text-muted'}">3. Đang giao</div>
            <div style="flex:1" class="${step >= 4 ? 'fw-bold' : 'text-muted'}">4. Hoàn thành</div>
          </div>
        </div>
      </c:otherwise>
    </c:choose>
    <table class="table table-bordered">
      <thead><tr><th>Sản phẩm</th><th>Giá</th><th>Số lượng</th><th>Thành tiền</th></tr></thead>
      <tbody>
      <c:forEach items="${lstDetail}" var="d">
        <tr><td>${fn:escapeXml(d.product_name)}</td>
            <td><fmt:formatNumber value="${d.price}" type="number"/> VNĐ</td>
            <td>${d.quantity}</td>
            <td><fmt:formatNumber value="${d.subtotal}" type="number"/> VNĐ</td></tr>
      </c:forEach>
      </tbody>
    </table>
    <c:if test="${order.points_used > 0}">
    <p class="text-end mb-1">Đã dùng <strong>${order.points_used} điểm</strong> trừ tiền cho đơn này.</p>
    </c:if>
    <c:if test="${order.points_earned > 0}">
    <p class="text-end mb-1 text-success">Đơn này đã cộng <strong>+${order.points_earned} điểm</strong> tích lũy cho bạn.</p>
    </c:if>
    <h4 class="text-end">Tổng cộng: <span class="text-danger"><fmt:formatNumber value="${order.total}" type="number"/> VNĐ</span></h4>

    <c:if test="${sessionScope.msg_order != null}">
    <div class="alert alert-success mt-3">${fn:escapeXml(sessionScope.msg_order)}</div>
    <c:remove var="msg_order" scope="session"/>
    </c:if>
    <c:if test="${order.status == 'COMPLETED'}">
      <div class="card p-4 mt-4 mb-3">
        <h5 class="mb-3">Đánh giá chất lượng giao hàng</h5>
        <c:choose>
          <c:when test="${serviceReview != null}">
            <p class="mb-1 text-warning fs-5"><c:forEach begin="1" end="5" var="i">${i <= serviceReview.rating ? '★' : '☆'}</c:forEach></p>
            <p class="mb-0">${fn:escapeXml(serviceReview.comment)}</p>
            <small class="text-muted">Bạn đã đánh giá lúc ${serviceReview.created_at}. Cảm ơn bạn!</small>
          </c:when>
          <c:otherwise>
            <form action="service-review" method="post"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"/>
              <input type="hidden" name="id_order" value="${order.id}"/>
              <div class="mb-3">
                <label class="form-label">Mức độ hài lòng *</label>
                <select name="rating" class="form-select" style="max-width:260px" required>
                  <option value="5">★★★★★ - Rất hài lòng</option>
                  <option value="4">★★★★☆ - Hài lòng</option>
                  <option value="3">★★★☆☆ - Bình thường</option>
                  <option value="2">★★☆☆☆ - Chưa hài lòng</option>
                  <option value="1">★☆☆☆☆ - Rất không hài lòng</option>
                </select>
              </div>
              <div class="mb-3">
                <label class="form-label">Nhận xét</label>
                <textarea name="comment" rows="3" class="form-control" placeholder="Giao hàng nhanh không, kem còn lạnh nguyên không..."></textarea>
              </div>
              <button type="submit" class="btn btn-primary">Gửi đánh giá</button>
            </form>
          </c:otherwise>
        </c:choose>
      </div>
    </c:if>
    <a href="invoice?id=${order.id}" class="btn btn-primary">In hóa đơn</a>
    <a href="orders" class="btn btn-outline-secondary">Quay lại danh sách đơn</a>
  </div>
</section>

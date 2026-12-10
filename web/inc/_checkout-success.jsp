<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="jakarta.tags.core" prefix="c" %>
<%@taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<section class="py-5">
  <div class="container text-center">
    <h1 class="text-success">Đặt hàng thành công!</h1>
    <c:if test="${order != null}">
    <p>Cảm ơn bạn đã mua kem tại Kem Lạnh Shop.</p>
    <p>Mã đơn hàng: <strong>#${order.id}</strong> - Tổng tiền: <strong><fmt:formatNumber value="${order.total}" type="number"/> VNĐ</strong></p>
    <p>Phương thức thanh toán: <strong>${order.payment_method}</strong> - Trạng thái thanh toán: <strong>${order.payment_status}</strong></p>
    </c:if>
    <a href="orders" class="btn btn-primary">Xem đơn hàng của tôi</a>
    <a href="home" class="btn btn-outline-secondary">Tiếp tục mua kem</a>
  </div>
</section>

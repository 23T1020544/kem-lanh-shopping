<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="jakarta.tags.core" prefix="c" %>
<%@taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<section class="py-5">
  <div class="container text-center">
    <h1 class="text-success">Đặt hàng thành công!</h1>
    <c:if test="${order != null}">
    <p>Cảm ơn bạn đã mua kem tại Kem Lạnh Shop.</p>
    <p>Mã đơn hàng: <strong>#${order.id}</strong> - Tổng tiền: <strong><fmt:formatNumber value="${order.total}" type="number"/> VNĐ</strong></p>
    <p>Phương thức thanh toán: <strong>${order.payment_method_label}</strong> - Trạng thái thanh toán: <strong>${order.payment_status_label}</strong> - Trạng thái đơn: <strong>${order.status_label}</strong></p>
    <c:if test="${order.online_paid}"><p class="text-success fw-bold">Thanh toán online thành công, đơn hàng đã được xác nhận tự động. Shop sẽ giao hàng sớm cho bạn!</p></c:if>
    <c:if test="${order.payment_method == 'COD'}"><p>Bạn thanh toán tiền mặt khi nhận hàng nhé.</p></c:if>
    </c:if>
    <a href="orders" class="btn btn-primary">Xem đơn hàng của tôi</a>
    <a href="home" class="btn btn-outline-secondary">Tiếp tục mua kem</a>
  </div>
</section>

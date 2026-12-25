<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="jakarta.tags.core" prefix="c" %>
<%@taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<%@taglib uri="jakarta.tags.functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="vi">
<head>
<meta charset="UTF-8"/>
<title>Hóa đơn đơn hàng #${order.id} - Kem Lạnh Shop</title>
<style>
  body{font-family:Arial,Helvetica,sans-serif;color:#222;max-width:800px;margin:24px auto;padding:0 16px;}
  .head{display:flex;justify-content:space-between;align-items:flex-start;border-bottom:3px solid #d6336c;padding-bottom:12px;}
  .shop{color:#d6336c;font-size:26px;font-weight:700;}
  h1{font-size:20px;text-align:center;margin:20px 0 4px;}
  .meta{text-align:center;color:#555;margin-bottom:16px;}
  table{width:100%;border-collapse:collapse;margin-top:12px;}
  th,td{border:1px solid #ccc;padding:8px;text-align:left;}
  th{background:#fdf0f5;}
  .right{text-align:right;}
  .total{font-size:18px;font-weight:700;color:#d6336c;}
  .actions{margin:20px 0;}
  .btn{display:inline-block;padding:10px 18px;background:#d6336c;color:#fff;text-decoration:none;border-radius:6px;border:none;cursor:pointer;font-size:15px;}
  .btn.gray{background:#6c757d;}
  @media print{.actions{display:none;}}
</style>
</head>
<body>
  <div class="head">
    <div>
      <div class="shop">KEM LẠNH SHOP</div>
      <div>77 Nguyễn Huệ, TP. Huế</div>
      <div>Hotline: 0901 000 001 - hotro@kemlanh.vn</div>
    </div>
    <div class="right">
      <div><strong>HÓA ĐƠN BÁN HÀNG</strong></div>
      <div>Mã đơn: #${order.id}</div>
      <div>Ngày đặt: ${order.created_at}</div>
    </div>
  </div>

  <h1>Chi tiết đơn hàng</h1>
  <div class="meta">Khách hàng: <strong>${fn:escapeXml(order.customer_name)}</strong> - ${fn:escapeXml(order.phone)}<br/>Địa chỉ giao: ${fn:escapeXml(order.address)}</div>

  <table>
    <thead><tr><th>STT</th><th>Sản phẩm</th><th class="right">Đơn giá</th><th class="right">Số lượng</th><th class="right">Thành tiền</th></tr></thead>
    <tbody>
    <c:set var="subtotal" value="0"/>
    <c:forEach items="${lstDetail}" var="d" varStatus="st">
      <tr>
        <td>${st.index + 1}</td>
        <td>${fn:escapeXml(d.product_name)}</td>
        <td class="right"><fmt:formatNumber value="${d.price}" type="number"/> VNĐ</td>
        <td class="right">${d.quantity}</td>
        <td class="right"><fmt:formatNumber value="${d.subtotal}" type="number"/> VNĐ</td>
      </tr>
      <c:set var="subtotal" value="${subtotal + d.subtotal}"/>
    </c:forEach>
    </tbody>
  </table>

  <table>
    <tr><td>Tạm tính</td><td class="right"><fmt:formatNumber value="${subtotal}" type="number"/> VNĐ</td></tr>
    <c:if test="${order.discount > 0}">
    <tr><td>Giảm giá <c:if test="${order.coupon_code != null}">(mã ${fn:escapeXml(order.coupon_code)})</c:if></td><td class="right">-<fmt:formatNumber value="${order.discount}" type="number"/> VNĐ</td></tr>
    </c:if>
    <tr><td>Phí giao hàng</td><td class="right"><fmt:formatNumber value="${order.total + order.discount - subtotal}" type="number"/> VNĐ</td></tr>
    <tr><td><strong>Tổng thanh toán</strong></td><td class="right total"><fmt:formatNumber value="${order.total}" type="number"/> VNĐ</td></tr>
  </table>

  <p>Phương thức thanh toán: <strong>${order.payment_method_label}</strong> - Trạng thái thanh toán: <strong>${order.payment_status_label}</strong><br/>
     Trạng thái đơn hàng: <strong>${order.status_label}</strong></p>
  <p><em>Cảm ơn quý khách đã mua hàng tại Kem Lạnh Shop!</em></p>

  <div class="actions">
    <button class="btn" onclick="window.print()">In hóa đơn / Lưu PDF</button>
    <a class="btn gray" href="${pageContext.request.contextPath}/orders">Quay lại đơn hàng</a>
  </div>
</body>
</html>

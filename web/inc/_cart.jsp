<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="jakarta.tags.core" prefix="c" %>
<%@taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<%@taglib uri="jakarta.tags.functions" prefix="fn" %>
<section class="py-5">
  <div class="container">
    <h1 class="mb-4">Giỏ hàng của bạn</h1>
    <c:if test="${sessionScope.cart_msg != null}">
      <div class="alert alert-warning"><c:out value="${sessionScope.cart_msg}"/></div>
      <c:remove var="cart_msg" scope="session"/>
    </c:if>
    <c:if test="${cart == null || cart.size() == 0}">
      <p>Giỏ hàng đang trống. <a href="home">Tiếp tục mua kem</a></p>
    </c:if>
    <c:if test="${cart != null && cart.size() > 0}">
    <table class="table table-bordered align-middle">
      <thead><tr><th>Sản phẩm</th><th>Giá</th><th>Số lượng</th><th>Thành tiền</th><th></th></tr></thead>
      <tbody>
      <c:forEach items="${cart}" var="item">
        <tr>
          <td><img src="${pageContext.request.contextPath}/assets/images/${item.product.image}" width="60" alt="${fn:escapeXml(item.product.name)}" loading="lazy"/> ${fn:escapeXml(item.product.name)}</td>
          <td><fmt:formatNumber value="${item.product.price}" type="number"/> VNĐ</td>
          <td>
            <div class="d-flex align-items-center">
              <a href="cart?action=update&id=${item.product.id}&quantity=${item.quantity - 1}" class="btn btn-sm btn-outline-secondary">−</a>
              <form action="cart" method="get" class="d-flex mx-1">
                <input type="hidden" name="action" value="update"/>
                <input type="hidden" name="id" value="${item.product.id}"/>
                <input type="number" name="quantity" value="${item.quantity}" min="0" class="form-control text-center" style="width: 70px"/>
                <button type="submit" class="btn btn-sm btn-outline-primary ms-1">Cập nhật</button>
              </form>
              <a href="cart?action=update&id=${item.product.id}&quantity=${item.quantity + 1}" class="btn btn-sm btn-outline-secondary">+</a>
            </div>
          </td>
          <td><fmt:formatNumber value="${item.subtotal}" type="number"/> VNĐ</td>
          <td><a href="cart?action=remove&id=${item.product.id}" class="btn btn-sm btn-danger" onclick="return confirm('Xóa sản phẩm này khỏi giỏ?')">Xóa</a></td>
        </tr>
      </c:forEach>
      </tbody>
    </table>
    <div class="text-end">
      <p class="mb-1">Tạm tính: <fmt:formatNumber value="${subtotal}" type="number"/> VNĐ</p>
      <p class="mb-1">Phí giao hàng: <c:if test="${shippingFee == 0}"><span class="text-success fw-bold">Miễn phí</span></c:if><c:if test="${shippingFee > 0}"><fmt:formatNumber value="${shippingFee}" type="number"/> VNĐ <span class="text-muted">(miễn phí cho đơn từ 300.000 VNĐ)</span></c:if></p>
      <h4>Tổng cộng: <span class="text-danger"><fmt:formatNumber value="${grandTotal}" type="number"/> VNĐ</span></h4>
    </div>
    <div class="text-end mt-3">
      <a href="cart?action=clear" class="btn btn-outline-danger" onclick="return confirm('Xóa toàn bộ giỏ hàng?')">Xoá toàn bộ giỏ</a>
      <a href="home" class="btn btn-outline-secondary">Tiếp tục mua kem</a>
      <a href="checkout" class="btn btn-primary btn-lg">Thanh toán</a>
    </div>
    </c:if>
  </div>
</section>

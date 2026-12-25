<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="jakarta.tags.core" prefix="c" %>
<%@taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<%@taglib uri="jakarta.tags.functions" prefix="fn" %>
<section class="py-5">
  <div class="container">
    <h1 class="mb-4">Thanh toán</h1>
    <c:if test="${error_checkout != null}">
    <div class="alert alert-danger">${fn:escapeXml(error_checkout)}</div>
    </c:if>
    <div class="row">
      <div class="col-md-7">
        <form action="checkout" method="post" onsubmit="return validateCheckout(this)"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"/>
          <div class="mb-3">
            <label class="form-label">Họ tên người nhận *</label>
            <input type="text" name="name" value="${fn:escapeXml(form_name != null ? form_name : user.name)}" required minlength="2" class="form-control"/>
          </div>
          <div class="mb-3">
            <label class="form-label">Số điện thoại *</label>
            <input type="tel" name="phone" value="${fn:escapeXml(form_phone != null ? form_phone : user.phone)}" required pattern="0[0-9]{9}" title="Số điện thoại gồm 10 chữ số, bắt đầu bằng 0" class="form-control"/>
          </div>
          <div class="mb-3">
            <label class="form-label">Địa chỉ giao hàng *</label>
            <textarea name="address" required minlength="10" class="form-control" rows="3" placeholder="Số nhà, đường, phường/xã, quận/huyện, tỉnh/thành phố">${fn:escapeXml(form_address != null ? form_address : user.address)}</textarea>
          </div>
          <div class="mb-3">
            <label class="form-label">Phương thức thanh toán *</label>
            <div class="form-check">
              <input class="form-check-input" type="radio" name="payment_method" value="COD" id="payCod" ${form_payment_method == null || form_payment_method == 'COD' ? 'checked' : ''}/>
              <label class="form-check-label" for="payCod">Thanh toán khi nhận hàng (COD)</label>
            </div>
            <div class="form-check">
              <input class="form-check-input" type="radio" name="payment_method" value="BANK_TRANSFER" id="payBank" ${form_payment_method == 'BANK_TRANSFER' ? 'checked' : ''}/>
              <label class="form-check-label" for="payBank">Chuyển khoản ngân hàng (giả lập)</label>
            </div>
            <div class="form-check">
              <input class="form-check-input" type="radio" name="payment_method" value="MOMO" id="payMomo" ${form_payment_method == 'MOMO' ? 'checked' : ''}/>
              <label class="form-check-label" for="payMomo">Ví MoMo (giả lập) - xác nhận tự động</label>
            </div>
            <div class="form-check">
              <input class="form-check-input" type="radio" name="payment_method" value="CARD" id="payCard" ${form_payment_method == 'CARD' ? 'checked' : ''}/>
              <label class="form-check-label" for="payCard">Thẻ thanh toán online (giả lập) - xác nhận tự động</label>
            </div>
            <div id="cardFields" class="card p-3 mt-2" style="display:none">
              <div class="alert alert-warning py-2">Đây là cổng thẻ <strong>giả lập phục vụ học tập</strong>. Chỉ dùng thẻ thử nghiệm <strong>4242 4242 4242 4242</strong>, hạn dùng tương lai như 12/30, CVV bất kỳ 3 số. <strong>Không nhập thẻ thật.</strong> Thanh toán thành công, đơn sẽ tự Đã thanh toán và Đã xác nhận.</div>
              <div class="mb-2">
                <label class="form-label">Số thẻ *</label>
                <input type="text" name="card_number" id="cardNumber" class="form-control" inputmode="numeric" autocomplete="cc-number" placeholder="4242 4242 4242 4242" maxlength="23"/>
              </div>
              <div class="mb-2">
                <label class="form-label">Tên chủ thẻ *</label>
                <input type="text" name="card_holder" class="form-control" autocomplete="cc-name" placeholder="NGUYEN VAN A" value="${fn:escapeXml(form_card_holder)}"/>
              </div>
              <div class="row">
                <div class="col-6 mb-2">
                  <label class="form-label">Hạn dùng (MM/YY) *</label>
                  <input type="text" name="card_expiry" id="cardExpiry" class="form-control" inputmode="numeric" autocomplete="cc-exp" placeholder="12/30" maxlength="5" value="${fn:escapeXml(form_card_expiry)}"/>
                </div>
                <div class="col-6 mb-2">
                  <label class="form-label">CVV *</label>
                  <input type="password" name="card_cvv" class="form-control" inputmode="numeric" autocomplete="cc-csc" placeholder="123" maxlength="4"/>
                </div>
              </div>
              <div class="form-text">Số thẻ và CVV không được lưu vào hệ thống. Thẻ thử nghiệm kết thúc 0002 sẽ bị ngân hàng giả lập từ chối để demo lỗi.</div>
            </div>
          </div>
          <c:if test="${pointsBalance > 0}">
          <div class="card p-3 mb-3">
            <h5 class="mb-2">Điểm tích lũy của bạn: <span class="text-danger fw-bold">${pointsBalance} điểm</span></h5>
            <label class="form-label">Dùng điểm trừ tiền (1 điểm = 1.000đ, tối đa ${pointsMax} điểm cho đơn này)</label>
            <input type="number" name="points_used" value="0" min="0" max="${pointsMax}" class="form-control" style="max-width:220px"/>
            <div class="form-text">Số tiền trừ bằng điểm sẽ được tính vào tổng đơn khi đặt hàng. Đơn hoàn thành bạn được cộng thêm 1 điểm mỗi 10.000đ.</div>
          </div>
          </c:if>
          <button type="submit" class="btn btn-primary btn-lg">Đặt hàng</button>
        </form>
      </div>
      <div class="col-md-5">
        <h4>Đơn hàng của bạn</h4>
        <table class="table">
          <c:forEach items="${cart}" var="item">
          <tr><td>${fn:escapeXml(item.product.name)} x ${item.quantity}</td>
              <td class="text-end"><fmt:formatNumber value="${item.subtotal}" type="number"/> VNĐ</td></tr>
          </c:forEach>
          <tr><td>Tạm tính</td><td class="text-end"><fmt:formatNumber value="${subtotal}" type="number"/> VNĐ</td></tr>
          <c:if test="${discount > 0}">
          <tr><td>Giảm giá <c:if test="${sessionScope.coupon != null}">(mã ${fn:escapeXml(sessionScope.coupon.code)})</c:if></td><td class="text-end text-success">-<fmt:formatNumber value="${discount}" type="number"/> VNĐ</td></tr>
          </c:if>
          <tr><td>Phí giao hàng</td><td class="text-end"><c:if test="${shippingFee == 0}"><span class="text-success fw-bold">Miễn phí</span></c:if><c:if test="${shippingFee > 0}"><fmt:formatNumber value="${shippingFee}" type="number"/> VNĐ</c:if></td></tr>
          <tr><th>Tổng cộng</th><th class="text-end text-danger"><fmt:formatNumber value="${grandTotal}" type="number"/> VNĐ</th></tr>
        </table>
        <div class="card p-3 mt-3">
          <h5>Mã giảm giá</h5>
          <c:if test="${sessionScope.coupon_msg != null}">
          <div class="alert alert-info py-2">${fn:escapeXml(sessionScope.coupon_msg)}</div>
          </c:if>
          <c:if test="${sessionScope.coupon == null}">
          <form action="apply-coupon" method="post" class="d-flex gap-2"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"/>
            <input type="text" name="code" class="form-control" placeholder="Nhập mã, ví dụ KEM10" required/>
            <button type="submit" class="btn btn-outline-primary">Áp dụng</button>
          </form>
          </c:if>
          <c:if test="${sessionScope.coupon != null}">
          <p class="mb-1">Đang dùng mã <strong>${fn:escapeXml(sessionScope.coupon.code)}</strong> (giảm ${sessionScope.coupon.percent}%). <a href="apply-coupon">Huỷ mã</a></p>
          </c:if>
          <p class="text-muted small mb-0">Mã đang chạy: KEM10 giảm 10% đơn từ 100.000đ, KEMMOI15 giảm 15% đơn từ 150.000đ, CUOITUAN20 giảm 20% đơn từ 250.000đ, SINHNHAT25 giảm 25% đơn từ 400.000đ.</p>
        </div>
      </div>
    </div>
  </div>
</section>

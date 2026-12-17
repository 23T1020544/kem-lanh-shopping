<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="jakarta.tags.core" prefix="c" %>
<%@taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<%@taglib uri="jakarta.tags.functions" prefix="fn" %>
<section class="py-5">
  <div class="container">
    <div class="row">
      <div class="col-md-6">
        <div class="product-media">
          <img src="${pageContext.request.contextPath}/assets/images/${fn:escapeXml(product.image)}" class="img-fluid rounded w-100" alt="${fn:escapeXml(product.name)}"/>
          <video class="product-video" muted loop playsinline preload="none"></video>
        </div>
        <p class="text-muted small mt-2">Đưa chuột vào ảnh để xem video cận cảnh sản phẩm.</p>
      </div>
      <div class="col-md-6">
        <h1>${fn:escapeXml(product.name)}<c:if test="${product.bestSeller}"> <span class="badge fs-6 align-middle" style="background:var(--kem-pink)">Bán chạy</span></c:if></h1>
        <h3 class="text-danger"><fmt:formatNumber value="${product.price}" type="number"/> VNĐ</h3>
        <p class="mb-2"><span class="text-warning fs-5"><c:forEach begin="1" end="5" var="i"><c:choose><c:when test="${i <= product.rating}">&#9733;</c:when><c:otherwise>&#9734;</c:otherwise></c:choose></c:forEach></span> <span class="text-muted">${product.ratingCount} đánh giá</span></p>
        <p class="text-muted mb-2">Đã bán: ${product.sold}</p>
        <p>${fn:escapeXml(product.description)}</p>
        <c:if test="${not empty product.ingredients}">
        <p><strong>Nguyên liệu:</strong> ${fn:escapeXml(product.ingredients)}</p>
        </c:if>
        <p>Trạng thái:
          <c:if test="${product.status && product.quantity > 0}"><span class="text-success">Còn hàng (${product.quantity})</span></c:if>
          <c:if test="${!product.status || product.quantity <= 0}"><span class="text-danger">Hết hàng / Ngừng bán</span></c:if>
        </p>
        <c:if test="${product.status && product.quantity > 0}">
        <form action="cart" method="get" class="d-flex flex-wrap align-items-center gap-2 mb-2">
          <input type="hidden" name="id" value="${product.id}"/>
          <div class="input-group" style="width:150px">
            <button type="button" class="btn btn-outline-secondary" onclick="var q=document.getElementById('detailQty');q.value=Math.max(1,parseInt(q.value||1)-1)">-</button>
            <input type="number" id="detailQty" name="quantity" value="1" min="1" max="${product.quantity}" class="form-control text-center"/>
            <button type="button" class="btn btn-outline-secondary" onclick="var q=document.getElementById('detailQty');q.value=Math.min(${product.quantity},parseInt(q.value||1)+1)">+</button>
          </div>
          <button type="submit" name="action" value="add" class="btn btn-primary btn-lg" ${product.quantity <= 0 ? 'disabled' : ''}>Thêm vào giỏ hàng</button>
          <button type="submit" name="action" value="buynow" class="btn btn-danger btn-lg" ${product.quantity <= 0 ? 'disabled' : ''}>Mua ngay</button>
        </form>
        </c:if>
        <c:if test="${inWishlist}">
        <a href="wishlist?action=remove&id=${product.id}&back=detail" class="btn btn-danger btn-lg">&#10084; Đã yêu thích</a>
        </c:if>
        <c:if test="${!inWishlist}">
        <a href="wishlist?action=add&id=${product.id}&back=detail" class="btn btn-outline-danger btn-lg">&#9825; Yêu thích</a>
        </c:if>
        <a href="home" class="btn btn-outline-secondary btn-lg">Tiếp tục mua kem</a>
      </div>
    </div>
    <header class="mb-4 mt-5"><h3>Kem cùng loại</h3></header>
    <div class="row">
      <c:forEach items="${lstRelated}" var="p">
        <c:if test="${p.id != product.id && p.status==true}">
          <c:set var="cardProduct" value="${p}" scope="request"/>
          <jsp:include page="_product-card.jsp"/>
        </c:if>
      </c:forEach>
    </div>

    <header class="mb-4 mt-5"><h3>Đánh giá sản phẩm (${lstReview.size()})</h3></header>
    <c:if test="${lstReview.size() == 0}"><p class="text-muted">Chưa có đánh giá nào cho sản phẩm này.</p></c:if>
    <c:forEach items="${lstReview}" var="review">
      <div class="border rounded p-3 mb-3">
        <strong>${fn:escapeXml(review.user_name)}</strong>
        <span class="text-warning"><c:forEach begin="1" end="5" var="i"><c:choose><c:when test="${i <= review.rating}">&#9733;</c:when><c:otherwise>&#9734;</c:otherwise></c:choose></c:forEach></span>
        <span class="text-muted small">${review.created_at}</span>
        <p class="mb-0 mt-1">${fn:escapeXml(review.comment)}</p>
      </div>
    </c:forEach>
    <c:if test="${canReview}">
      <div class="card p-3 mt-4">
        <h5>Viết đánh giá của bạn</h5>
        <form action="review" method="post"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"/>
          <input type="hidden" name="id_product" value="${product.id}"/>
          <div class="mb-2">
            <label class="form-label">Số sao *</label><br/>
            <c:forEach begin="1" end="5" var="i">
              <div class="form-check form-check-inline">
                <input class="form-check-input" type="radio" name="rating" value="${i}" id="star${i}" ${i == 5 ? 'checked' : ''}/>
                <label class="form-check-label" for="star${i}">${i} &#9733;</label>
              </div>
            </c:forEach>
          </div>
          <div class="mb-2">
            <label class="form-label">Nhận xét *</label>
            <textarea name="comment" class="form-control" rows="3" required minlength="3" maxlength="500" placeholder="Kem ngon không bạn?"></textarea>
          </div>
          <button type="submit" class="btn btn-primary">Gửi đánh giá</button>
        </form>
      </div>
    </c:if>
    <c:if test="${sessionScope.user != null && !canReview}">
      <p class="text-muted mt-3">Chỉ khách đã mua và nhận hàng thành công mới được đánh giá sản phẩm này, mỗi khách đánh giá 1 lần.</p>
    </c:if>
    <c:if test="${sessionScope.user == null}">
      <p class="text-muted mt-3"><a href="login">Đăng nhập</a> và mua sản phẩm này để viết đánh giá.</p>
    </c:if>
  </div>

    <c:if test="${not empty lstRecent}">
    <header class="mb-4 mt-5"><h3>Bạn đã xem gần đây</h3></header>
    <div class="row">
      <c:forEach items="${lstRecent}" var="p">
        <c:set var="cardProduct" value="${p}" scope="request"/>
        <jsp:include page="_product-card.jsp"/>
      </c:forEach>
    </div>
    </c:if>
</section>
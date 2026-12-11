<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="jakarta.tags.core" prefix="c" %>
<%@taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<%@taglib uri="jakarta.tags.functions" prefix="fn" %>
<section class="py-5">
  <div class="container">
    <h1 class="mb-4">Sản phẩm yêu thích của bạn</h1>
    <c:if test="${lstWishlist.size() == 0}">
      <p>Bạn chưa có sản phẩm yêu thích nào. <a href="home">Xem kem ngon</a> và bấm nút Yêu thích nhé.</p>
    </c:if>
    <div class="row">
      <c:forEach items="${lstWishlist}" var="product">
        <div class="col-lg-3 col-md-6 d-flex">
          <div class="card w-100 my-2 shadow-2-strong">
            <div class="product-media"><img src="${pageContext.request.contextPath}/assets/images/${fn:escapeXml(product.image)}" class="card-img-top" style="aspect-ratio: 1/1" alt="${fn:escapeXml(product.name)}" loading="lazy" /><c:if test="${product.bestSeller}"><span class="best-badge">Bán chạy</span></c:if><c:if test="${product.quantity <= 0}"><span class="out-badge">Hết hàng</span></c:if></div>
            <div class="card-body d-flex flex-column">
              <h5 class="card-type"><a href="product-detail?id=${product.id}" class="text-decoration-none">${fn:escapeXml(product.name)}</a></h5>
              <p class="card-text"><fmt:formatNumber value="${product.price}" type="number"/> VNĐ</p>
              <p class="card-text mb-1"><span class="text-warning"><c:forEach begin="1" end="5" var="i"><c:choose><c:when test="${i <= product.rating}">&#9733;</c:when><c:otherwise>&#9734;</c:otherwise></c:choose></c:forEach></span> <span class="text-muted small">(${product.ratingCount} đánh giá)</span></p>
              <p class="text-muted small mb-1">Đã bán: ${product.sold}</p>
              <div class="card-footer d-flex align-items-end pt-3 px-0 pb-0 mt-auto">
                <a href="cart?action=add&id=${product.id}" class="btn btn-primary shadow-0 me-1">Thêm vào giỏ</a>
                <a href="wishlist?action=remove&id=${product.id}" class="btn btn-outline-danger shadow-0">Bỏ thích</a>
              </div>
            </div>
          </div>
        </div>
      </c:forEach>
    </div>
  </div>
</section>

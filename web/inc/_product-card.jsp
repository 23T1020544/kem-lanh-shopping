<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="jakarta.tags.core" prefix="c" %>
<%@taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<%@taglib uri="jakarta.tags.functions" prefix="fn" %>
<%--
    The san pham dung chung cho moi danh sach (trang chu, loc/tim kiem,
    kem cung loai...): anh + nhan Ban chay + ten + gia + sao danh gia
    + da ban + nut Them vao gio / Chi tiet.
    Trang cha dat san pham vao bien cardProduct roi include file nay:
        <c:set var="cardProduct" value="${product}" scope="request"/>
        <jsp:include page="_product-card.jsp"/>
--%>
<div class="col-lg-3 col-md-6 d-flex">
  <div class="card w-100 my-2 shadow-2-strong">
    <div class="product-media"><img src="${pageContext.request.contextPath}/assets/images/${cardProduct.image}" class="card-img-top" style="aspect-ratio: 1/1" alt="${fn:escapeXml(cardProduct.name)}" loading="lazy" /><c:if test="${cardProduct.bestSeller}"><span class="best-badge">Bán chạy</span></c:if><c:if test="${cardProduct.quantity <= 0}"><span class="out-badge">Hết hàng</span></c:if></div>
    <div class="card-body d-flex flex-column">
      <h5 class="card-type"><a href="product-detail?id=${cardProduct.id}" class="text-decoration-none">${fn:escapeXml(cardProduct.name)}</a></h5>
      <p class="card-text"><fmt:formatNumber value="${cardProduct.price}" type="number"/> VNĐ</p>
      <p class="card-text mb-1"><span class="text-warning"><c:forEach begin="1" end="5" var="i"><c:choose><c:when test="${i <= cardProduct.rating}">&#9733;</c:when><c:otherwise>&#9734;</c:otherwise></c:choose></c:forEach></span> <span class="text-muted small">(${cardProduct.ratingCount} đánh giá)</span></p>
      <p class="text-muted small mb-1">Đã bán: ${cardProduct.sold}</p>
      <div class="card-footer d-flex align-items-end pt-3 px-0 pb-0 mt-auto">
        <c:choose><c:when test="${cardProduct.quantity > 0}"><a href="cart?action=add&id=${cardProduct.id}" class="btn btn-primary shadow-0 me-1">Thêm vào giỏ</a></c:when><c:otherwise><button type="button" class="btn btn-secondary shadow-0 me-1" disabled>Hết hàng</button></c:otherwise></c:choose>
        <a href="product-detail?id=${cardProduct.id}" class="btn btn-outline-secondary shadow-0">Chi tiết</a>
      </div>
    </div>
  </div>
</div>

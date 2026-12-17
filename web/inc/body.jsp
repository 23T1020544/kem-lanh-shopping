<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="jakarta.tags.core" prefix="c" %>
<%@taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<%@taglib uri="jakarta.tags.functions" prefix="fn" %>
 <!--products-->
        <div id="products"></div>
        <c:if test="${q != null}">
        <section class="reveal">
            <div class="container my-5">
                <header class="mb-4"><h3>Kết quả tìm kiếm: "${fn:escapeXml(q)}" (${lstProduct.size()} sản phẩm)</h3></header>
                <c:if test="${lstProduct.size() == 0}"><p>Không tìm thấy sản phẩm nào. <a href="home">Xem tất cả kem</a></p></c:if>
                <div class="row">
                    <c:forEach items="${lstProduct}" var="product">
                      <c:if test="${product.status==true}">
                        <c:set var="cardProduct" value="${product}" scope="request"/>
                        <jsp:include page="_product-card.jsp"/>
                      </c:if>
                    </c:forEach>
                </div>
            </div>
        </section>
        </c:if>

        <c:if test="${q == null}">
        <section class="reveal">
            <div class="container mt-4">
                <form action="home" method="get" class="row g-2 align-items-end bg-light p-3 rounded">
                    <c:if test="${id_category != null}"><input type="hidden" name="id_category" value="${id_category}"/></c:if>
                    <div class="col-md-3">
                        <label class="form-label">Giá từ (VNĐ)</label>
                        <input type="number" name="min" value="${min}" min="0" step="1000" class="form-control" placeholder="0"/>
                    </div>
                    <div class="col-md-3">
                        <label class="form-label">Giá đến (VNĐ)</label>
                        <input type="number" name="max" value="${max}" min="0" step="1000" class="form-control" placeholder="500000"/>
                    </div>
                    <div class="col-md-3">
                        <label class="form-label">Sắp xếp</label>
                        <select name="sort" class="form-select">
                            <option value="" ${sort == null || sort == '' ? 'selected' : ''}>Mặc định</option>
                            <option value="price-asc" ${sort == 'price-asc' ? 'selected' : ''}>Giá tăng dần</option>
                            <option value="price-desc" ${sort == 'price-desc' ? 'selected' : ''}>Giá giảm dần</option>
                            <option value="best" ${sort == 'best' ? 'selected' : ''}>Bán chạy nhất</option>
                            <option value="newest" ${sort == 'newest' ? 'selected' : ''}>Mới nhất</option>
                        </select>
                    </div>
                    <div class="col-md-3 d-flex gap-2">
                        <button type="submit" class="btn btn-primary flex-fill">Lọc sản phẩm</button>
                        <a href="home${id_category != null ? '?id_category='.concat(id_category) : ''}" class="btn btn-outline-secondary">Xoá lọc</a>
                    </div>
                </form>
            </div>
        </section>
        </c:if>

        <c:if test="${flatView == true}">
        <section class="reveal">
            <div class="container my-4">
                <header class="mb-4"><h3>${totalProducts} sản phẩm</h3></header>
                <c:if test="${totalProducts == 0}"><p>Không có sản phẩm nào phù hợp bộ lọc. <a href="home">Xem tất cả kem</a></p></c:if>
                <div class="row">
                    <c:forEach items="${lstProduct}" var="product">
                        <c:set var="cardProduct" value="${product}" scope="request"/>
                        <jsp:include page="_product-card.jsp"/>
                    </c:forEach>
                </div>
                <c:if test="${totalPages > 1}">
                <nav class="mt-4">
                  <ul class="pagination justify-content-center">
                    <c:forEach begin="1" end="${totalPages}" var="pg">
                    <li class="page-item ${pg == currentPage ? 'active' : ''}"><a class="page-link" href="home?page=${pg}<c:if test="${id_category != null}">&id_category=${id_category}</c:if><c:if test="${min != null && min != ''}">&min=${min}</c:if><c:if test="${max != null && max != ''}">&max=${max}</c:if><c:if test="${sort != null && sort != ''}">&sort=${sort}</c:if>">${pg}</a></li>
                    </c:forEach>
                  </ul>
                </nav>
                </c:if>
            </div>
        </section>
        </c:if>

        <c:if test="${q == null && id_category==null && flatView != true}">
        <section class="reveal">
            <div class="container my-5">
                <header class="mb-4"><h3>Sản phẩm bán chạy nhất</h3></header>
                <div class="row">
                    <c:forEach items="${lstBestSeller}" var="product">
                      <c:if test="${product.status==true}">
                        <c:set var="cardProduct" value="${product}" scope="request"/>
                        <jsp:include page="_product-card.jsp"/>
                      </c:if>
                    </c:forEach>
                </div>
            </div>
        </section>
        <c:if test="${not empty lstRecent}">
        <section class="reveal">
            <div class="container my-5">
                <header class="mb-4"><h3>Bạn đã xem gần đây</h3></header>
                <div class="row">
                    <c:forEach items="${lstRecent}" var="product">
                      <c:set var="cardProduct" value="${product}" scope="request"/>
                      <jsp:include page="_product-card.jsp"/>
                    </c:forEach>
                </div>
            </div>
        </section>
        </c:if>
        <c:forEach items="${lstCategory}" var="category">
        <section class="reveal">
            <div class="container my-5">
                <header class="mb-4 d-flex justify-content-between align-items-center">
                    <h3 class="mb-0">${fn:escapeXml(category.name)}</h3>
                    <a href="home?id_category=${category.id}" class="btn btn-outline-primary btn-sm">Xem thêm</a>
                </header>
                <div class="row">
                    <c:forEach items="${lstProduct}" var="product">
                      <c:if test="${category.id == product.id_category && product.status==true}">
                        <c:set var="cardProduct" value="${product}" scope="request"/>
                        <jsp:include page="_product-card.jsp"/>
                      </c:if>
                    </c:forEach>
                </div>
            </div>
        </section>
        </c:forEach>
        </c:if>

        <c:if test="${q == null && id_category!=null && flatView != true}">
        <c:forEach items="${lstCategory}" var="category">
         <c:if test="${category.id==id_category}">
            <section class="reveal">
            <div class="container my-5">
                <header class="mb-4 d-flex justify-content-between align-items-center">
                    <h3 class="mb-0">${fn:escapeXml(category.name)}</h3>
                    <a href="home?id_category=${category.id}" class="btn btn-outline-primary btn-sm">Xem thêm</a>
                </header>
                <div class="row">
                    <c:forEach items="${lstProduct}" var="product">
                      <c:if test="${category.id == product.id_category && product.status==true}">
                        <c:set var="cardProduct" value="${product}" scope="request"/>
                        <jsp:include page="_product-card.jsp"/>
                      </c:if>
                    </c:forEach>
                </div>
            </div>
        </section>
         </c:if>
        </c:forEach>
        </c:if>
        <!--products-->

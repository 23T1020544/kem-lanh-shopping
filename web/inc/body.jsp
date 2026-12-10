<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="jakarta.tags.core" prefix="c" %>
<%@taglib uri="jakarta.tags.fmt" prefix="fmt" %>
 <!--products-->
        <div id="products"></div>
        <c:if test="${q != null}">
        <section>
            <div class="container my-5">
                <header class="mb-4"><h3>Kết quả tìm kiếm: "${q}" (${lstProduct.size()} sản phẩm)</h3></header>
                <c:if test="${lstProduct.size() == 0}"><p>Không tìm thấy sản phẩm nào. <a href="home">Xem tất cả kem</a></p></c:if>
                <div class="row">
                    <c:forEach items="${lstProduct}" var="product">
                      <c:if test="${product.status==true}">
                        <div class="col-lg-3 col-md-6 d-flex">
                        <div class="card w-100 my-2 shadow-2-strong">
                            <img src="${pageContext.request.contextPath}/assets/images/${product.image}" class="card-img-top" style="aspect-ratio: 1/1" />
                            <div class="card-body d-flex flex-column">
                                <h5 class="card-type"><a href="product-detail?id=${product.id}" class="text-decoration-none">${product.name}</a></h5>
                                <p class="card-text"><fmt:formatNumber value="${product.price}" type="number"/> VNĐ</p>
                                <p class="card-text mb-1"><span class="text-warning"><c:forEach begin="1" end="5" var="i"><c:choose><c:when test="${i <= product.rating}">&#9733;</c:when><c:otherwise>&#9734;</c:otherwise></c:choose></c:forEach></span> <span class="text-muted small">(${product.ratingCount} đánh giá)</span></p>
                                <div class="card-footer d-flex align-items-end pt-3 px-0 pb-0 mt-auto">
                                    <a href="cart?action=add&id=${product.id}" class="btn btn-primary shadow-0 me-1">Thêm vào giỏ</a>
                                    <a href="product-detail?id=${product.id}" class="btn btn-outline-secondary shadow-0">Chi tiết</a>
                                </div>
                            </div>
                        </div>
                    </div>
                      </c:if>
                    </c:forEach>
                </div>
            </div>
        </section>
        </c:if>

        <c:if test="${q == null}">
        <section>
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
        <section>
            <div class="container my-4">
                <header class="mb-4"><h3>${totalProducts} sản phẩm</h3></header>
                <c:if test="${totalProducts == 0}"><p>Không có sản phẩm nào phù hợp bộ lọc. <a href="home">Xem tất cả kem</a></p></c:if>
                <div class="row">
                    <c:forEach items="${lstProduct}" var="product">
                        <div class="col-lg-3 col-md-6 d-flex">
                        <div class="card w-100 my-2 shadow-2-strong">
                            <img src="${pageContext.request.contextPath}/assets/images/${product.image}" class="card-img-top" style="aspect-ratio: 1/1" />
                            <div class="card-body d-flex flex-column">
                                <h5 class="card-type"><a href="product-detail?id=${product.id}" class="text-decoration-none">${product.name}</a></h5>
                                <p class="card-text"><fmt:formatNumber value="${product.price}" type="number"/> VNĐ</p>
                                <p class="card-text mb-1"><span class="text-warning"><c:forEach begin="1" end="5" var="i"><c:choose><c:when test="${i <= product.rating}">&#9733;</c:when><c:otherwise>&#9734;</c:otherwise></c:choose></c:forEach></span> <span class="text-muted small">(${product.ratingCount} đánh giá)</span></p>
                                <div class="card-footer d-flex align-items-end pt-3 px-0 pb-0 mt-auto">
                                    <a href="cart?action=add&id=${product.id}" class="btn btn-primary shadow-0 me-1">Thêm vào giỏ</a>
                                    <a href="product-detail?id=${product.id}" class="btn btn-outline-secondary shadow-0">Chi tiết</a>
                                </div>
                            </div>
                        </div>
                    </div>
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
        <section>
            <div class="container my-5">
                <header class="mb-4"><h3>Sản phẩm bán chạy nhất</h3></header>
                <div class="row">
                    <c:forEach items="${lstBestSeller}" var="product">
                      <c:if test="${product.status==true}">
                        <div class="col-lg-3 col-md-6 d-flex">
                        <div class="card w-100 my-2 shadow-2-strong">
                            <div class="product-media"><img src="${pageContext.request.contextPath}/assets/images/${product.image}" class="card-img-top" style="aspect-ratio: 1/1" /><span class="best-badge">Bán chạy</span></div>
                            <div class="card-body d-flex flex-column">
                                <h5 class="card-type"><a href="product-detail?id=${product.id}" class="text-decoration-none">${product.name}</a></h5>
                                <p class="card-text"><fmt:formatNumber value="${product.price}" type="number"/> VNĐ</p>
                                <p class="card-text mb-1"><span class="text-warning"><c:forEach begin="1" end="5" var="i"><c:choose><c:when test="${i <= product.rating}">&#9733;</c:when><c:otherwise>&#9734;</c:otherwise></c:choose></c:forEach></span> <span class="text-muted small">(${product.ratingCount} đánh giá)</span></p>
                                <p class="text-muted small mb-1">Đã bán: ${product.sold}</p>
                                <div class="card-footer d-flex align-items-end pt-3 px-0 pb-0 mt-auto">
                                    <a href="cart?action=add&id=${product.id}" class="btn btn-primary shadow-0 me-1">Thêm vào giỏ</a>
                                    <a href="product-detail?id=${product.id}" class="btn btn-outline-secondary shadow-0">Chi tiết</a>
                                </div>
                            </div>
                        </div>
                    </div>
                      </c:if>
                    </c:forEach>
                </div>
            </div>
        </section>
        <c:forEach items="${lstCategory}" var="category">
        <section>
            <div class="container my-5">
                <header class="mb-4">
                    <h3>${category.name}</h3>
                </header>
                <div class="row">
                    <c:forEach items="${lstProduct}" var="product">
                      <c:if test="${category.id == product.id_category && product.status==true}">
                        <div class="col-lg-3 col-md-6 d-flex">
                        <div class="card w-100 my-2 shadow-2-strong">
                            <img src="${pageContext.request.contextPath}/assets/images/${product.image}" class="card-img-top" style="aspect-ratio: 1/1" />
                            <div class="card-body d-flex flex-column">
                                <h5 class="card-type"><a href="product-detail?id=${product.id}" class="text-decoration-none">${product.name}</a></h5>
                                <p class="card-text"><fmt:formatNumber value="${product.price}" type="number"/> VNĐ</p>
                                <p class="card-text mb-1"><span class="text-warning"><c:forEach begin="1" end="5" var="i"><c:choose><c:when test="${i <= product.rating}">&#9733;</c:when><c:otherwise>&#9734;</c:otherwise></c:choose></c:forEach></span> <span class="text-muted small">(${product.ratingCount} đánh giá)</span></p>
                                <div class="card-footer d-flex align-items-end pt-3 px-0 pb-0 mt-auto">
                                    <a href="cart?action=add&id=${product.id}" class="btn btn-primary shadow-0 me-1">Thêm vào giỏ</a>
                                    <a href="product-detail?id=${product.id}" class="btn btn-outline-secondary shadow-0">Chi tiết</a>
                                </div>
                            </div>
                        </div>
                    </div>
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
            <section>
            <div class="container my-5">
                <header class="mb-4">
                    <h3>${category.name}</h3>
                </header>
                <div class="row">
                    <c:forEach items="${lstProduct}" var="product">
                      <c:if test="${category.id == product.id_category && product.status==true}">
                        <div class="col-lg-3 col-md-6 d-flex">
                        <div class="card w-100 my-2 shadow-2-strong">
                            <img src="${pageContext.request.contextPath}/assets/images/${product.image}" class="card-img-top" style="aspect-ratio: 1/1" />
                            <div class="card-body d-flex flex-column">
                                <h5 class="card-type"><a href="product-detail?id=${product.id}" class="text-decoration-none">${product.name}</a></h5>
                                <p class="card-text"><fmt:formatNumber value="${product.price}" type="number"/> VNĐ</p>
                                <p class="card-text mb-1"><span class="text-warning"><c:forEach begin="1" end="5" var="i"><c:choose><c:when test="${i <= product.rating}">&#9733;</c:when><c:otherwise>&#9734;</c:otherwise></c:choose></c:forEach></span> <span class="text-muted small">(${product.ratingCount} đánh giá)</span></p>
                                <div class="card-footer d-flex align-items-end pt-3 px-0 pb-0 mt-auto">
                                    <a href="cart?action=add&id=${product.id}" class="btn btn-primary shadow-0 me-1">Thêm vào giỏ</a>
                                    <a href="product-detail?id=${product.id}" class="btn btn-outline-secondary shadow-0">Chi tiết</a>
                                </div>
                            </div>
                        </div>
                    </div>
                      </c:if>
                    </c:forEach>
                </div>
            </div>
        </section>
         </c:if>
        </c:forEach>
        </c:if>
        <!--products-->

// Goi y san pham ngay khi go vao o tim kiem
(function () {
    var input = document.getElementById('searchInput');
    var box = document.getElementById('searchSuggest');
    if (!input || !box) return;
    var ctx = input.getAttribute('data-ctx') || '';
    var timer = null;

    function hide() { box.style.display = 'none'; box.innerHTML = ''; }
    function formatPrice(n) { return n.toString().replace(/\B(?=(\d{3})+(?!\d))/g, '.') + ' VNĐ'; }

    input.addEventListener('input', function () {
        var q = input.value.trim();
        clearTimeout(timer);
        if (q.length < 1) { hide(); return; }
        timer = setTimeout(function () {
            fetch(ctx + '/search-suggest?q=' + encodeURIComponent(q))
                .then(function (r) { return r.json(); })
                .then(function (items) {
                    if (input.value.trim() !== q) return;
                    if (!items || items.length === 0) {
                        box.innerHTML = '<div class="search-suggest-empty">Không tìm thấy kem nào</div>';
                    } else {
                        box.innerHTML = items.map(function (p) {
                            return '<a class="search-suggest-item" href="' + ctx + '/product-detail?id=' + p.id + '">' +
                                '<img src="' + ctx + '/assets/images/' + p.image + '" alt=""/>' +
                                '<span class="search-suggest-name">' + p.name + '</span>' +
                                '<span class="search-suggest-price">' + formatPrice(p.price) + '</span></a>';
                        }).join('');
                    }
                    box.style.display = 'block';
                })
                .catch(function () { hide(); });
        }, 250);
    });
    document.addEventListener('click', function (e) {
        if (!box.contains(e.target) && e.target !== input) hide();
    });
    input.addEventListener('keydown', function (e) { if (e.key === 'Escape') hide(); });
    input.addEventListener('focus', function () {
        if (box.innerHTML !== '') box.style.display = 'block';
    });
})();

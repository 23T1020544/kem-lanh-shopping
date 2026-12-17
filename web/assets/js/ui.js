/* Hieu ung giao dien: hien dan khi cuon, nut len dau trang, tim kiem nhanh trong bang admin. */
(function () {
    // Hien dan cac muc co class reveal khi cuon toi
    var revealEls = document.querySelectorAll('.reveal');
    if ('IntersectionObserver' in window && revealEls.length) {
        var io = new IntersectionObserver(function (entries) {
            entries.forEach(function (e) {
                if (e.isIntersecting) {
                    e.target.classList.add('revealed');
                    io.unobserve(e.target);
                }
            });
        }, { threshold: 0.08 });
        revealEls.forEach(function (el) { io.observe(el); });
    } else {
        revealEls.forEach(function (el) { el.classList.add('revealed'); });
    }

    // Nut len dau trang
    var topBtn = document.getElementById('backToTop');
    if (topBtn) {
        window.addEventListener('scroll', function () {
            topBtn.classList.toggle('show', window.scrollY > 500);
        }, { passive: true });
        topBtn.addEventListener('click', function () {
            window.scrollTo({ top: 0, behavior: 'smooth' });
        });
    }

    // Tim kiem nhanh: o nhap co data-table-search="<id vung chua dong>"
    document.querySelectorAll('[data-table-search]').forEach(function (input) {
        var target = document.getElementById(input.getAttribute('data-table-search'));
        if (!target) return;
        input.addEventListener('input', function () {
            var q = input.value.trim().toLowerCase();
            var rows = target.querySelectorAll('[data-search-row], tbody tr');
            rows.forEach(function (row) {
                row.style.display = row.textContent.toLowerCase().indexOf(q) >= 0 ? '' : 'none';
            });
        });
    });
    // Thong bao nho (toast) goc tren ben phai
    function showToast(message, ok) {
        var box = document.getElementById('toastBox');
        if (!box) {
            box = document.createElement('div');
            box.id = 'toastBox';
            box.style.cssText = 'position:fixed;top:76px;right:16px;z-index:2000;display:flex;flex-direction:column;gap:8px;max-width:min(360px,90vw)';
            document.body.appendChild(box);
        }
        var toast = document.createElement('div');
        toast.className = 'alert ' + (ok === false ? 'alert-warning' : 'alert-success') + ' shadow mb-0 py-2 px-3';
        toast.style.cssText = 'opacity:0;transition:opacity .25s';
        toast.textContent = message;
        box.appendChild(toast);
        requestAnimationFrame(function () { toast.style.opacity = '1'; });
        setTimeout(function () {
            toast.style.opacity = '0';
            setTimeout(function () { toast.remove(); }, 300);
        }, 2600);
    }
    window.showToast = showToast;

    // Them vao gio hang bang AJAX: chi hien thong bao, khong chuyen trang
    function addToCartAjax(url) {
        var sep = url.indexOf('?') >= 0 ? '&' : '?';
        fetch(url + sep + 'ajax=1', { headers: { 'X-Requested-With': 'XMLHttpRequest' } })
            .then(function (r) { return r.json(); })
            .then(function (data) {
                showToast(data.message, data.ok);
                var badge = document.getElementById('cartCountBadge');
                if (badge && typeof data.cartCount !== 'undefined') {
                    badge.textContent = data.cartCount;
                }
            })
            .catch(function () {
                // Mat mang thi quay ve cach cu: tai lai trang kem thong bao
                window.location.href = url;
            });
    }

    document.querySelectorAll('a[href*="cart?action=add"]').forEach(function (link) {
        link.addEventListener('click', function (e) {
            e.preventDefault();
            addToCartAjax(link.getAttribute('href'));
        });
    });

    // Form o trang chi tiet: nut "Them vao gio hang" (action=add) dung AJAX,
    // nut "Mua ngay" (action=buynow) giu nguyen chuyen sang thanh toan
    document.querySelectorAll('form[action$="cart"]').forEach(function (form) {
        var addBtn = form.querySelector('button[name="action"][value="add"]');
        if (!addBtn) return;
        addBtn.addEventListener('click', function (e) {
            e.preventDefault();
            var params = new URLSearchParams(new FormData(form));
            params.set('action', 'add');
            addToCartAjax(form.getAttribute('action') + '?' + params.toString());
        });
    });

    // Thong bao flash tu server (khi khong dung AJAX)
    if (window.__toastMsg) {
        showToast(window.__toastMsg, window.__toastOk !== false);
    }

})();

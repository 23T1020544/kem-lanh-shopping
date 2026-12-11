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
})();

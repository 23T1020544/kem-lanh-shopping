// Chatbox ho tro: gui cau hoi len ChatServlet, server tra loi bang du lieu
// that trong database (gia san pham, ban chay, ma giam gia, trang thai don).
// Neu mat ket noi toi server thi tam tra loi cuc bo cho vai cau co ban.
(function () {
    var toggle = document.getElementById('chatToggle');
    var box = document.getElementById('chatBox');
    var messages = document.getElementById('chatMessages');
    var form = document.getElementById('chatForm');
    var input = document.getElementById('chatInput');
    if (!toggle || !box) return;
    var ctx = window.CTX || '';
    var greeted = false;

    function scrollBottom() {
        messages.scrollTop = messages.scrollHeight;
    }
    function addMessage(text, who) {
        var div = document.createElement('div');
        div.className = 'chat-msg ' + who;
        div.textContent = String(text == null ? '' : text)
            .replace(/\*\*/g, '').replace(/__/g, '').replace(/`/g, '');
        messages.appendChild(div);
        scrollBottom();
        return div;
    }
    function formatPrice(v) {
        return String(v).replace(/\B(?=(\d{3})+(?!\d))/g, '.') + 'đ';
    }
    function updateCartBadge(count) {
        var badge = document.getElementById('cartCountBadge');
        if (badge && typeof count !== 'undefined') badge.textContent = count;
    }
    function addProducts(products, canBuy) {
        if (!products || !products.length) return;
        var wrap = document.createElement('div');
        wrap.className = 'chat-products';
        products.forEach(function (p) {
            var card = document.createElement('div');
            card.className = 'chat-product';
            var a = document.createElement('a');
            a.className = 'chat-product-link';
            a.href = ctx + '/product-detail?id=' + p.id;
            var img = document.createElement('img');
            img.src = ctx + '/assets/images/' + p.image;
            img.alt = p.name;
            var info = document.createElement('span');
            var name = document.createElement('span');
            name.className = 'chat-product-name';
            name.textContent = p.name;
            var price = document.createElement('span');
            price.className = 'chat-product-price';
            price.textContent = formatPrice(p.price) + (p.inStock === false ? ' - Hết hàng' : '');
            info.appendChild(name);
            info.appendChild(price);
            a.appendChild(img);
            a.appendChild(info);
            card.appendChild(a);
            if (canBuy !== false && p.inStock !== false) {
                var btn = document.createElement('button');
                btn.type = 'button';
                btn.className = 'chat-add-cart';
                btn.textContent = 'Thêm vào giỏ';
                btn.addEventListener('click', function () {
                    btn.disabled = true;
                    fetch(ctx + '/cart?action=add&id=' + p.id + '&quantity=1&ajax=1',
                            { headers: { 'X-Requested-With': 'XMLHttpRequest' } })
                        .then(function (r) { return r.json(); })
                        .then(function (data) {
                            updateCartBadge(data.cartCount);
                            if (window.showToast) window.showToast(data.message, data.ok);
                            else addMessage(data.message, 'bot');
                        })
                        .catch(function () { addMessage('Mình chưa thêm vào giỏ được, bạn thử lại giúp mình nhé.', 'bot'); })
                        .then(function () { btn.disabled = false; });
                });
                card.appendChild(btn);
            }
            wrap.appendChild(card);
        });
        messages.appendChild(wrap);
        scrollBottom();
    }
    function renderSuggestions(list) {
        var quick = box.querySelector('.chat-quick');
        if (!quick || !list || !list.length) return;
        quick.querySelectorAll('button[data-q]').forEach(function (b) { b.remove(); });
        var human = document.getElementById('chatHumanBtn');
        list.forEach(function (text) {
            var btn = document.createElement('button');
            btn.type = 'button';
            btn.setAttribute('data-q', text);
            btn.textContent = text;
            btn.addEventListener('click', function () { ask(text); });
            if (human) quick.insertBefore(btn, human); else quick.appendChild(btn);
        });
    }
    function addTyping() {
        var div = document.createElement('div');
        div.className = 'chat-msg bot chat-typing';
        div.setAttribute('aria-label', 'Shop đang trả lời');
        for (var i = 0; i < 3; i++) {
            var dot = document.createElement('span');
            dot.className = 'chat-typing-dot';
            div.appendChild(dot);
        }
        messages.appendChild(div);
        scrollBottom();
        return div;
    }
    function localReply(q) {
        var s = q.toLowerCase();
        if (s.indexOf('ship') >= 0 || s.indexOf('giao') >= 0) {
            return 'Phí giao hàng là 25.000đ bạn nhé, và MIỄN PHÍ cho đơn từ 300.000đ.';
        }
        if (s.indexOf('thanh toán') >= 0 || s.indexOf('momo') >= 0) {
            return 'Shop nhận COD, chuyển khoản ngân hàng, ví MoMo hoặc thẻ thanh toán online bạn nhé.';
        }
        if (s.indexOf('giờ') >= 0) {
            return 'Shop mở cửa 8h00 - 22h00 hằng ngày bạn nhé.';
        }
        return 'Mình đang mất kết nối tới máy chủ nên chưa tra được. Bạn gọi hotline 0901 000 001 giúp shop nhé.';
    }
    function ask(q) {
        if (!q || !q.trim()) return;
        addMessage(q, 'user');
        input.value = '';
        var typing = addTyping();
        var body = new URLSearchParams();
        body.append('message', q);
        fetch(ctx + '/chat', { method: 'POST', body: body })
            .then(function (r) { return r.json(); })
            .then(function (data) {
                typing.remove();
                addMessage(data.reply, 'bot');
                addProducts(data.products, data.canBuy);
                updateCartBadge(data.cartCount);
                renderSuggestions(data.suggestions);
            })
            .catch(function () {
                typing.remove();
                addMessage(localReply(q), 'bot');
            });
    }
    toggle.addEventListener('click', function () {
        var open = box.style.display === 'flex';
        box.style.display = open ? 'none' : 'flex';
        if (!open && !greeted) {
            greeted = true;
            setTimeout(function () {
                addMessage('Chào bạn! Mình là trợ lý của Kem Lạnh Shop. Mình tra được giá kem, kem bán chạy, mã giảm giá và trạng thái đơn hàng của bạn — cần gì cứ nhắn mình nhé.', 'bot');
            }, 300);
        }
        if (!open) input.focus();
    });
    form.addEventListener('submit', function (e) {
        e.preventDefault();
        ask(input.value);
    });
    box.querySelectorAll('.chat-quick button[data-q]').forEach(function (btn) {
        btn.addEventListener('click', function () { ask(btn.getAttribute('data-q')); });
    });
    var humanBtn = document.getElementById('chatHumanBtn');
    if (humanBtn) {
        humanBtn.addEventListener('click', function () {
            addMessage('Gặp nhân viên', 'user');
            addMessage('Bạn gọi hotline 0901 000 001 (8h00 - 22h00), nhắn Zalo theo số đó, hoặc để lại góp ý tại trang Liên hệ - Góp ý, shop sẽ xử lý và phản hồi sớm nhất nhé!', 'bot');
            setTimeout(function () { window.location.href = (window.CTX || '') + '/contact'; }, 1600);
        });
    }
})();

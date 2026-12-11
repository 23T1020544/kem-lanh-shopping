/*
 * Hieu ung kem roi nhe o trang chu: cac cay kem va hat com mau
 * roi cham, lac lu nhe. Chi chay o trang chu (file nay chi duoc
 * nap trong home.jsp), khong chan thao tac bam chuot, tu tat khi
 * trinh duyet bat che do giam chuyen dong (prefers-reduced-motion).
 */
(function () {
    if (window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches) {
        return;
    }
    var canvas = document.createElement('canvas');
    canvas.setAttribute('aria-hidden', 'true');
    canvas.style.cssText = 'position:fixed;inset:0;width:100%;height:100%;'
        + 'pointer-events:none;z-index:999;';
    document.body.appendChild(canvas);
    var ctx = canvas.getContext('2d');

    var ICONS = ['\u{1F366}', '\u{1F368}', '\u{1F367}']; // kem oc que, kem ly, kem bao
    var COLORS = ['#d6336c', '#f783ac', '#ffd43b', '#69db7c', '#4dabf7', '#9775fa'];
    var particles = [];
    var W = 0, H = 0;

    function resize() {
        W = canvas.width = window.innerWidth;
        H = canvas.height = window.innerHeight;
    }
    window.addEventListener('resize', resize);
    resize();

    function spawn(p, randomY) {
        p.isIcon = Math.random() < 0.55;
        p.icon = ICONS[Math.floor(Math.random() * ICONS.length)];
        p.color = COLORS[Math.floor(Math.random() * COLORS.length)];
        p.size = p.isIcon ? 18 + Math.random() * 18 : 3 + Math.random() * 4;
        p.x = Math.random() * W;
        p.y = randomY ? Math.random() * H : -40;
        p.speed = 0.35 + Math.random() * 0.75;      // roi cham
        p.sway = 0.6 + Math.random() * 1.4;         // bien do lac lu
        p.phase = Math.random() * Math.PI * 2;
        p.spin = (Math.random() - 0.5) * 0.01;
        p.angle = (Math.random() - 0.5) * 0.5;
        p.alpha = 0.55 + Math.random() * 0.4;
        return p;
    }

    var COUNT = Math.min(26, Math.max(12, Math.floor(window.innerWidth / 60)));
    for (var i = 0; i < COUNT; i++) {
        particles.push(spawn({}, true));
    }

    var running = true;
    document.addEventListener('visibilitychange', function () {
        running = !document.hidden;
        if (running) requestAnimationFrame(tick);
    });

    function tick() {
        if (!running) return;
        ctx.clearRect(0, 0, W, H);
        for (var i = 0; i < particles.length; i++) {
            var p = particles[i];
            p.y += p.speed;
            p.phase += 0.012;
            p.angle += p.spin;
            var x = p.x + Math.sin(p.phase) * 24 * p.sway;
            ctx.save();
            ctx.globalAlpha = p.alpha;
            ctx.translate(x, p.y);
            ctx.rotate(p.angle);
            if (p.isIcon) {
                ctx.font = p.size + 'px "Segoe UI Emoji","Apple Color Emoji","Noto Color Emoji",sans-serif';
                ctx.textAlign = 'center';
                ctx.textBaseline = 'middle';
                ctx.fillText(p.icon, 0, 0);
            } else {
                ctx.fillStyle = p.color;
                ctx.beginPath();
                ctx.ellipse(0, 0, p.size, p.size * 0.45, 0, 0, Math.PI * 2);
                ctx.fill();
            }
            ctx.restore();
            if (p.y > H + 40) spawn(p, false);
        }
        requestAnimationFrame(tick);
    }
    requestAnimationFrame(tick);
})();

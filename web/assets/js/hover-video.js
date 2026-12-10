// Phat video can canh cua chinh san pham khi dua chuot vao anh o trang chi tiet.
// Moi san pham co 1 video rieng lam tu anh that cua san pham do:
// ten video = ten file anh doi duoi thanh .mp4 trong assets/videos.
(function () {
    var ctx = window.CTX || '';
    document.querySelectorAll('.product-media').forEach(function (media) {
        var video = media.querySelector('.product-video');
        var img = media.querySelector('img');
        if (!video || !img) return;
        var src = img.getAttribute('src') || '';
        var file = src.substring(src.lastIndexOf('/') + 1).replace(/\.(jpg|jpeg|png)$/i, '.mp4');
        if (!file) return;
        media.addEventListener('mouseenter', function () {
            if (!video.getAttribute('src')) {
                video.setAttribute('src', ctx + '/assets/videos/' + file);
            }
            media.classList.add('playing');
            var p = video.play();
            if (p && p.catch) p.catch(function () {});
        });
        media.addEventListener('mouseleave', function () {
            media.classList.remove('playing');
            video.pause();
        });
    });
})();

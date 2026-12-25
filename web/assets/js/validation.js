
// validation.js - Kiem tra du lieu phia client (kem theo validation phia server trong Servlet)
function showError(msg) { alert(msg); return false; }

function validateLogin(form) {
    if (form.emailphone.value.trim() === "") return showError("Vui long nhap email hoac so dien thoai!");
    if (form.password.value.length < 6) return showError("Mat khau phai co it nhat 6 ky tu!");
    return true;
}

function validateRegister(form) {
    if (form.name.value.trim().length < 2) return showError("Ho ten phai co it nhat 2 ky tu!");
    var emailPattern = /^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/;
    if (!emailPattern.test(form.email.value.trim())) return showError("Email khong dung dinh dang!");
    if (!/^0\d{9}$/.test(form.phone.value.trim())) return showError("So dien thoai phai gom 10 chu so va bat dau bang 0!");
    if (form.password.value.length < 6) return showError("Mat khau phai co it nhat 6 ky tu!");
    if (form.password.value !== form.confirm_password.value) return showError("Mat khau nhap lai khong khop!");
    return true;
}

function validateCheckout(form) {
    if (form.name.value.trim().length < 2) return showError("Vui long nhap ho ten nguoi nhan!");
    if (!/^0\d{9}$/.test(form.phone.value.trim())) return showError("So dien thoai phai gom 10 chu so va bat dau bang 0!");
    if (form.address.value.trim().length < 10) return showError("Vui long nhap dia chi giao hang day du!");
    var pay = form.querySelector('input[name="payment_method"]:checked');
    if (pay && pay.value === "CARD") return validateCardFields(form);
    return true;
}

function validateProduct(form) {
    if (form.name.value.trim().length < 2) return showError("Ten san pham phai co it nhat 2 ky tu!");
    if (Number(form.price.value) <= 0) return showError("Gia san pham phai lon hon 0!");
    if (Number(form.quantity.value) < 0) return showError("So luong khong duoc am!");
    return true;
}

// Thanh toan the online GIA LAP: hien/an form the, dinh dang so the, kiem tra Luhn
function luhnValid(digits) {
    if (digits.length < 13 || digits.length > 19) return false;
    var sum = 0, dbl = false;
    for (var i = digits.length - 1; i >= 0; i--) {
        var d = digits.charCodeAt(i) - 48;
        if (d < 0 || d > 9) return false;
        if (dbl) { d *= 2; if (d > 9) d -= 9; }
        sum += d; dbl = !dbl;
    }
    return sum % 10 === 0;
}
function validateCardFields(form) {
    var digits = (form.card_number.value || "").replace(/[^0-9]/g, "");
    if (digits.length < 13 || digits.length > 19) return showError("So the phai gom 13 den 19 chu so!");
    if (!luhnValid(digits)) return showError("So the khong hop le. Hay dung the thu nghiem 4242 4242 4242 4242!");
    if (form.card_holder.value.trim().length < 2) return showError("Vui long nhap ten chu the!");
    var exp = form.card_expiry.value.trim();
    if (!/^(0[1-9]|1[0-2])\/[0-9]{2}$/.test(exp)) return showError("Han dung the phai dung dinh dang MM/YY, vi du 12/30!");
    var parts = exp.split("/"), now = new Date();
    var expDate = new Date(2000 + Number(parts[1]), Number(parts[0]), 0);
    if (expDate < now) return showError("The da het han dung!");
    if (!/^[0-9]{3,4}$/.test(form.card_cvv.value.trim())) return showError("Ma CVV phai gom 3 hoac 4 chu so!");
    return true;
}
document.addEventListener("DOMContentLoaded", function () {
    var radios = document.querySelectorAll('input[name="payment_method"]');
    var box = document.getElementById("cardFields");
    if (!box || radios.length === 0) return;
    function toggle() {
        var card = document.getElementById("payCard");
        box.style.display = card && card.checked ? "block" : "none";
    }
    radios.forEach(function (r) { r.addEventListener("change", toggle); });
    toggle();
    var num = document.getElementById("cardNumber");
    if (num) num.addEventListener("input", function () {
        var d = num.value.replace(/[^0-9]/g, "").slice(0, 19);
        num.value = d.replace(/(.{4})/g, "$1 ").trim();
    });
    var exp = document.getElementById("cardExpiry");
    if (exp) exp.addEventListener("input", function () {
        var d = exp.value.replace(/[^0-9]/g, "").slice(0, 4);
        exp.value = d.length > 2 ? d.slice(0, 2) + "/" + d.slice(2) : d;
    });
});

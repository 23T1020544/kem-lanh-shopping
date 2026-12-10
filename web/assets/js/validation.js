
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
    return true;
}

function validateProduct(form) {
    if (form.name.value.trim().length < 2) return showError("Ten san pham phai co it nhat 2 ky tu!");
    if (Number(form.price.value) <= 0) return showError("Gia san pham phai lon hon 0!");
    if (Number(form.quantity.value) < 0) return showError("So luong khong duoc am!");
    return true;
}

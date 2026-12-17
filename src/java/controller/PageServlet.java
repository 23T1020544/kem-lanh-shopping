package controller;

import data.dao.Database;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Cac trang tinh cua shop: Gioi thieu, Lien he, Chinh sach.
 * Form lien he luu tin nhan vao bang contacts de admin doc.
 */
@WebServlet(name = "PageServlet", urlPatterns = {"/about", "/contact", "/policy", "/faq"})
public class PageServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        request.setAttribute("lstCategory", Database.getCategoryDao().findAll());
        switch (path) {
            case "/about":
                request.setAttribute("title", "Giới thiệu");
                request.getRequestDispatcher("/views/about.jsp").forward(request, response);
                break;
            case "/contact":
                request.setAttribute("title", "Liên hệ - Góp ý");
                request.getRequestDispatcher("/views/contact.jsp").forward(request, response);
                break;
            case "/faq":
                request.setAttribute("title", "Câu hỏi thường gặp");
                request.getRequestDispatcher("/views/faq.jsp").forward(request, response);
                break;
            default:
                request.setAttribute("title", "Chính sách");
                request.getRequestDispatcher("/views/policy.jsp").forward(request, response);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        if (!"/contact".equals(request.getServletPath())) {
            response.sendRedirect("home");
            return;
        }
        String type = request.getParameter("type");
        if (!"GOP_Y".equals(type) && !"KHIEU_NAI".equals(type) && !"DON_HANG".equals(type)) {
            type = "KHAC";
        }
        Integer id_order = null;
        String orderParam = request.getParameter("id_order");
        if (orderParam != null && !orderParam.trim().isEmpty()) {
            try {
                int v = Integer.parseInt(orderParam.trim());
                if (v > 0) id_order = v;
            } catch (NumberFormatException e) {
                // ma don khong hop le thi bo qua
            }
        }
        model.User currentUser = (model.User) request.getSession().getAttribute("user");
        Integer id_user = currentUser == null ? null : currentUser.getId();
        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String message = request.getParameter("message");
        String error = null;
        if (name == null || name.trim().length() < 2) {
            error = "Vui lòng nhập họ tên (ít nhất 2 ký tự)!";
        } else if (email == null || !email.contains("@")) {
            error = "Vui lòng nhập email hợp lệ!";
        } else if (message == null || message.trim().length() < 10) {
            error = "Nội dung liên hệ cần ít nhất 10 ký tự!";
        }
        if (error == null) {
            boolean ok = Database.getContactDao().insert(id_user, id_order, type, name.trim(), email.trim(),
                    phone == null ? null : phone.trim(), message.trim());
            if (ok) {
                Database.getNotificationDao().notifyAdmins("Góp ý mới từ khách",
                        name.trim() + " vừa gửi nội dung loại " + type + ".", "admin/contacts");
                request.setAttribute("msg_contact", "Cảm ơn bạn đã gửi góp ý! Shop sẽ xử lý và phản hồi qua email/số điện thoại của bạn trong thời gian sớm nhất." + (id_user != null ? " Bạn có thể xem trạng thái xử lý trong trang Tài khoản cá nhân." : ""));
            } else {
                error = "Gửi liên hệ thất bại, vui lòng thử lại hoặc gọi hotline 0901 000 001!";
            }
        }
        if (error != null) {
            request.setAttribute("error_contact", error);
        }
        request.setAttribute("lstCategory", Database.getCategoryDao().findAll());
        request.setAttribute("title", "Liên hệ - Góp ý");
        request.getRequestDispatcher("/views/contact.jsp").forward(request, response);
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }
}

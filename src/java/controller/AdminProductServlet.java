/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import data.dao.Database;
import model.Product;
import model.User;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Part;
import java.io.File;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 *
 * @author tinhl
 */
@WebServlet(name = "AdminProductServlet", urlPatterns = {"/admin/products"})
@MultipartConfig(maxFileSize = 2 * 1024 * 1024, maxRequestSize = 3 * 1024 * 1024)
public class AdminProductServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action != null && action.equals("delete")) {
            try {
                Database.getProductDao().delete(Integer.parseInt(request.getParameter("id")));
            } catch (NumberFormatException e) { }
            response.sendRedirect(request.getContextPath() + "/admin/products");
            return;
        }
        if (action != null && (action.equals("add") || action.equals("edit"))) {
            if (action.equals("edit")) {
                try {
                    Product product = Database.getProductDao().find(Integer.parseInt(request.getParameter("id")));
                    request.setAttribute("product", product);
                } catch (NumberFormatException e) { }
            }
            request.setAttribute("lstCategory", Database.getCategoryDao().findAll());
            request.setAttribute("title", "Nhập sản phẩm");
            request.getRequestDispatcher("/views/admin/product-form.jsp").forward(request, response);
            return;
        }
        request.setAttribute("lstProduct", Database.getProductDao().findAll());
        request.setAttribute("title", "Quản lý sản phẩm");
        request.getRequestDispatcher("/views/admin/products.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        if ("import".equals(request.getParameter("action"))) {
            importCsv(request, response);
            return;
        }
        String idParam = request.getParameter("id");
        String name = request.getParameter("name");
        String image = request.getParameter("image");
        String description = request.getParameter("description");
        String ingredients = request.getParameter("ingredients");
        String error = null;
        int id_category = 0;
        double price = 0;
        int quantity = 0;
        try {
            id_category = Integer.parseInt(request.getParameter("id_category"));
            price = Double.parseDouble(request.getParameter("price"));
            quantity = Integer.parseInt(request.getParameter("quantity"));
        } catch (NumberFormatException e) {
            error = "Giá và số lượng phải là số hợp lệ!";
        }
        if (error == null && (name == null || name.trim().length() < 2)) {
            error = "Tên sản phẩm phải có ít nhất 2 ký tự!";
        }
        if (error == null && price <= 0) {
            error = "Giá sản phẩm phải lớn hơn 0!";
        }
        if (error == null && quantity < 0) {
            error = "Số lượng không được âm!";
        }
        boolean status = request.getParameter("status") != null;
        if (error != null) {
            request.setAttribute("error_product", error);
            request.setAttribute("lstCategory", Database.getCategoryDao().findAll());
            request.setAttribute("title", "Nhập sản phẩm");
            request.getRequestDispatcher("/views/admin/product-form.jsp").forward(request, response);
            return;
        }
        // Anh tai len truc tiep (neu co) duoc uu tien hon ten file go tay
        try {
            Part filePart = request.getPart("imageFile");
            if (filePart != null && filePart.getSize() > 0) {
                String submitted = filePart.getSubmittedFileName();
                String ext = "";
                int dot = submitted == null ? -1 : submitted.lastIndexOf('.');
                if (dot >= 0) {
                    ext = submitted.substring(dot + 1).toLowerCase();
                }
                if (!ext.equals("jpg") && !ext.equals("jpeg") && !ext.equals("png")
                        && !ext.equals("webp") && !ext.equals("gif")) {
                    request.setAttribute("error_product", "Ảnh tải lên phải là file jpg, png, webp hoặc gif!");
                    request.setAttribute("lstCategory", Database.getCategoryDao().findAll());
                    request.setAttribute("title", "Nhập sản phẩm");
                    request.getRequestDispatcher("/views/admin/product-form.jsp").forward(request, response);
                    return;
                }
                String base = submitted.substring(0, dot).toLowerCase()
                        .replaceAll("[^a-z0-9]+", "-").replaceAll("^-+|-+$", "");
                if (base.isEmpty()) {
                    base = "kem";
                }
                String fileName = base + "-" + System.currentTimeMillis() + "." + ext;
                String dir = getServletContext().getRealPath("/assets/images");
                new File(dir).mkdirs();
                filePart.write(dir + File.separator + fileName);
                image = fileName;
            }
        } catch (Exception e) {
            request.setAttribute("error_product", "Tải ảnh lên thất bại (ảnh tối đa 2MB), vui lòng thử lại!");
            request.setAttribute("lstCategory", Database.getCategoryDao().findAll());
            request.setAttribute("title", "Nhập sản phẩm");
            request.getRequestDispatcher("/views/admin/product-form.jsp").forward(request, response);
            return;
        }
        if (image == null || image.trim().isEmpty()) {
            image = "kem-que-1.jpg";
        }
        if (idParam == null || idParam.isEmpty()) {
            Database.getProductDao().insert(id_category, image.trim(), name.trim(), price, quantity, status, description, ingredients);
        } else {
            Database.getProductDao().update(Integer.parseInt(idParam), id_category, image.trim(), name.trim(), price, quantity, status, description, ingredients);
        }
        response.sendRedirect(request.getContextPath() + "/admin/products");
    }


    /** Nhap san pham hang loat tu file CSV (UTF-8).
     *  Cot: name,id_category,price,quantity,image,description,ingredients
     *  Dong dau tien la tieu de se duoc bo qua. Dong loi bi bo qua, bao so dong thanh cong/that bai. */
    private void importCsv(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        int ok = 0;
        int fail = 0;
        try {
            Part part = request.getPart("csvFile");
            java.util.Set<Integer> categoryIds = new java.util.HashSet<>();
            for (model.Category c : Database.getCategoryDao().findAll()) {
                categoryIds.add(c.getId());
            }
            try (java.io.BufferedReader reader = new java.io.BufferedReader(
                    new java.io.InputStreamReader(part.getInputStream(), java.nio.charset.StandardCharsets.UTF_8))) {
                String line;
                boolean first = true;
                while ((line = reader.readLine()) != null) {
                    line = line.replace("\uFEFF", "").trim();
                    if (line.isEmpty()) {
                        continue;
                    }
                    if (first && line.toLowerCase().startsWith("name")) {
                        first = false;
                        continue;
                    }
                    first = false;
                    try {
                        java.util.List<String> cols = parseCsvLine(line);
                        String name = cols.get(0).trim();
                        int idCategory = Integer.parseInt(cols.get(1).trim());
                        double price = Double.parseDouble(cols.get(2).trim());
                        int quantity = Integer.parseInt(cols.get(3).trim());
                        String image = cols.size() > 4 ? cols.get(4).trim() : "";
                        String description = cols.size() > 5 ? cols.get(5).trim() : "";
                        String ingredients = cols.size() > 6 ? cols.get(6).trim() : "";
                        if (name.isEmpty() || !categoryIds.contains(idCategory) || price <= 0 || quantity < 0) {
                            fail++;
                            continue;
                        }
                        Database.getProductDao().insert(idCategory, image, name, price, quantity, true, description, ingredients);
                        ok++;
                    } catch (Exception e) {
                        fail++;
                    }
                }
            }
        } catch (Exception e) {
            request.getSession().setAttribute("msg_admin", "Nhập CSV thất bại: không đọc được file. Kiểm tra lại định dạng file mẫu.");
            response.sendRedirect(request.getContextPath() + "/admin/products");
            return;
        }
        request.getSession().setAttribute("msg_admin",
                "Nhập CSV xong: thành công " + ok + " sản phẩm, bỏ qua " + fail + " dòng lỗi.");
        response.sendRedirect(request.getContextPath() + "/admin/products");
    }

    /** Tach mot dong CSV, ho tro dau nhay kep chua dau phay. */
    private java.util.List<String> parseCsvLine(String line) {
        java.util.List<String> cols = new java.util.ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    cur.append('"');
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (ch == ',' && !inQuotes) {
                cols.add(cur.toString());
                cur.setLength(0);
            } else {
                cur.append(ch);
            }
        }
        cols.add(cur.toString());
        return cols;
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }
}

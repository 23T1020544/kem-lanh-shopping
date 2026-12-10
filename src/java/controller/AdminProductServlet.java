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
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 *
 * @author tinhl
 */
@WebServlet(name = "AdminProductServlet", urlPatterns = {"/admin/products"})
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

    @Override
    public String getServletInfo() {
        return "Short description";
    }
}

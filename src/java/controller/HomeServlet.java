/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import data.dao.Database;
import java.util.List;
import model.Category;
import model.Product;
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
@WebServlet(name = "HomeServlet", urlPatterns = {"/home"})
public class HomeServlet extends HttpServlet {

    private Double parsePrice(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Category> lstCategory = Database.getCategoryDao().findAll();
        request.setAttribute("lstCategory", lstCategory);
        String id_category = request.getParameter("id_category");
        String q = request.getParameter("q");
        String minParam = request.getParameter("min");
        String maxParam = request.getParameter("max");
        String sort = request.getParameter("sort");
        String pageParam = request.getParameter("page");
        boolean filtering = minParam != null || maxParam != null || sort != null || pageParam != null;

        if (q != null && !q.trim().isEmpty()) {
            request.setAttribute("lstProduct", Database.getProductDao().search(q.trim()));
            request.setAttribute("q", q.trim());
        } else if (id_category != null && !id_category.isEmpty() || filtering) {
            Integer idCategory = null;
            try {
                if (id_category != null && !id_category.isEmpty()) {
                    idCategory = Integer.parseInt(id_category);
                }
            } catch (NumberFormatException e) {
                // bo qua danh muc khong hop le
            }
            Double min = parsePrice(minParam);
            Double max = parsePrice(maxParam);
            int page = 1;
            try {
                if (pageParam != null) {
                    page = Math.max(1, Integer.parseInt(pageParam));
                }
            } catch (NumberFormatException e) {
                page = 1;
            }
            int pageSize = 12;
            int total = Database.getProductDao().countFiltered(idCategory, min, max);
            int totalPages = Math.max(1, (int) Math.ceil((double) total / pageSize));
            if (page > totalPages) {
                page = totalPages;
            }
            request.setAttribute("lstProduct", Database.getProductDao().findFiltered(idCategory, min, max, sort, page, pageSize));
            request.setAttribute("flatView", true);
            request.setAttribute("currentPage", page);
            request.setAttribute("totalPages", totalPages);
            request.setAttribute("totalProducts", total);
            request.setAttribute("min", minParam);
            request.setAttribute("max", maxParam);
            request.setAttribute("sort", sort);
        } else {
            request.setAttribute("lstProduct", Database.getProductDao().findAll());
            request.setAttribute("lstBestSeller", Database.getProductDao().findBestSellers(8));
            java.util.List<Integer> recentIds = (java.util.List<Integer>) request.getSession().getAttribute("recentIds");
            if (recentIds != null && !recentIds.isEmpty()) {
                java.util.List<model.Product> lstRecent = new java.util.ArrayList<>();
                for (Integer rid : recentIds) {
                    model.Product rp = Database.getProductDao().find(rid);
                    if (rp != null && rp.isStatus()) {
                        lstRecent.add(rp);
                    }
                }
                request.setAttribute("lstRecent", lstRecent);
            }
        }
        request.setAttribute("id_category", id_category);
        request.setAttribute("title", "Trang chủ - Kem Lạnh Shop");
        request.getRequestDispatcher("/views/home.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }
}

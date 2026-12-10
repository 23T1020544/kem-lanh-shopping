package controller;

import data.dao.Database;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Product;

/**
 * Tra ve danh sach san pham goi y dang JSON cho o tim kiem
 * (hien goi y ngay khi nguoi dung dang go).
 */
@WebServlet(name = "SearchSuggestServlet", urlPatterns = {"/search-suggest"})
public class SearchSuggestServlet extends HttpServlet {

    private String escapeJson(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", " ").replace("\r", " ");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        String q = request.getParameter("q");
        StringBuilder json = new StringBuilder("[");
        if (q != null && !q.trim().isEmpty()) {
            List<Product> lst = Database.getProductDao().search(q.trim());
            int limit = Math.min(lst.size(), 8);
            for (int i = 0; i < limit; i++) {
                Product p = lst.get(i);
                if (i > 0) {
                    json.append(",");
                }
                json.append("{\"id\":").append(p.getId())
                    .append(",\"name\":\"").append(escapeJson(p.getName())).append("\"")
                    .append(",\"price\":").append((long) p.getPrice())
                    .append(",\"image\":\"").append(escapeJson(p.getImage())).append("\"}");
            }
        }
        json.append("]");
        try (PrintWriter out = response.getWriter()) {
            out.print(json.toString());
        }
    }
}

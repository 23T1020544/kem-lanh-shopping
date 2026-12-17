/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import data.dao.Database;
import jakarta.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;
import model.CartItem;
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
@WebServlet(name = "CartServlet", urlPatterns = {"/cart"})
public class CartServlet extends HttpServlet {

    private List<CartItem> getCart(HttpSession session) {
        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");
        if (cart == null) {
            cart = new ArrayList<>();
            session.setAttribute("cart", cart);
        }
        return cart;
    }

    private void updateCartCount(HttpSession session, List<CartItem> cart) {
        int count = 0;
        double total = 0;
        for (CartItem item : cart) {
            count += item.getQuantity();
            total += item.getSubtotal();
        }
        session.setAttribute("cartCount", count);
        session.setAttribute("cartTotal", total);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        List<CartItem> cart = getCart(session);
        String action = request.getParameter("action");
        String idParam = request.getParameter("id");
        if ("clear".equals(action)) {
            cart.clear();
            updateCartCount(session, cart);
            response.sendRedirect("buynow".equals(action) ? "checkout" : "cart");
            return;
        }
        if (action != null && idParam != null) {
            String toastMsg = null;
            boolean toastOk = true;
            try {
                int id = Integer.parseInt(idParam);
                if (action.equals("add") || action.equals("buynow")) {
                    int addQty = 1;
                    try {
                        addQty = Math.max(1, Integer.parseInt(request.getParameter("quantity")));
                    } catch (Exception e) {
                        addQty = 1;
                    }
                    Product product = Database.getProductDao().find(id);
                    if (product != null) {
                        toastMsg = "Đã thêm " + product.getName() + " vào giỏ hàng!";
                    }
                    if (product != null && product.isStatus() && product.getQuantity() > 0) {
                        boolean found = false;
                        for (CartItem item : cart) {
                            if (item.getProduct().getId() == id) {
                                int wanted = item.getQuantity() + addQty;
                                if (wanted <= product.getQuantity()) {
                                    item.setQuantity(wanted);
                                } else {
                                    item.setQuantity(product.getQuantity());
                                    session.setAttribute("cart_msg", "Sản phẩm " + product.getName() + " chỉ còn " + product.getQuantity() + " trong kho!");
                                    toastMsg = "Sản phẩm " + product.getName() + " chỉ còn " + product.getQuantity() + " trong kho, giỏ hàng đã lấy tối đa!";
                                    toastOk = false;
                                }
                                found = true;
                                break;
                            }
                        }
                        if (!found) {
                            if (addQty > product.getQuantity()) {
                                session.setAttribute("cart_msg", "Sản phẩm " + product.getName() + " chỉ còn " + product.getQuantity() + " trong kho!");
                                toastMsg = "Sản phẩm " + product.getName() + " chỉ còn " + product.getQuantity() + " trong kho, giỏ hàng đã lấy tối đa!";
                                toastOk = false;
                                addQty = product.getQuantity();
                            }
                            cart.add(new CartItem(product, addQty));
                        }
                    } else if (product != null) {
                        session.setAttribute("cart_msg", "Sản phẩm " + product.getName() + " đã hết hàng hoặc ngừng bán!");
                        toastMsg = "Sản phẩm " + product.getName() + " đã hết hàng hoặc ngừng bán!";
                        toastOk = false;
                    }
                } else if (action.equals("remove")) {
                    cart.removeIf(item -> item.getProduct().getId() == id);
                } else if (action.equals("update")) {
                    int quantity = Integer.parseInt(request.getParameter("quantity"));
                    Product product = Database.getProductDao().find(id);
                    for (CartItem item : cart) {
                        if (item.getProduct().getId() == id) {
                            if (quantity <= 0) {
                                cart.remove(item);
                            } else if (product != null && quantity > product.getQuantity()) {
                                item.setQuantity(Math.max(1, product.getQuantity()));
                                session.setAttribute("cart_msg", "Sản phẩm " + product.getName() + " chỉ còn " + product.getQuantity() + " trong kho!");
                            } else {
                                item.setQuantity(quantity);
                            }
                            break;
                        }
                    }
                }
            } catch (NumberFormatException e) {
                // bo qua tham so khong hop le
            }
            updateCartCount(session, cart);
            if ("add".equals(action)) {
                // Them vao gio: chi thong bao, o lai trang dang xem (khong sang trang gio hang)
                if ("1".equals(request.getParameter("ajax"))) {
                    response.setContentType("application/json;charset=UTF-8");
                    String msg = toastMsg == null ? "Đã thêm vào giỏ hàng!" : toastMsg;
                    String json = "{\"ok\":" + toastOk
                            + ",\"cartCount\":" + session.getAttribute("cartCount")
                            + ",\"message\":\"" + msg.replace("\\", "\\\\").replace("\"", "\\\"") + "\"}";
                    response.getWriter().write(json);
                    return;
                }
                if (toastMsg != null) {
                    session.setAttribute("toast_msg", toastMsg);
                    session.setAttribute("toast_msg_json",
                            "\"" + toastMsg.replace("\\", "\\\\").replace("\"", "\\\"") + "\"");
                    session.setAttribute("toast_ok", toastOk);
                }
                String referer = request.getHeader("Referer");
                response.sendRedirect(referer != null && !referer.isEmpty() ? referer : "home");
                return;
            }
            if ("add".equals(action)) {
                // Them vao gio: chi thong bao, o lai trang dang xem (khong sang trang gio hang)
                if ("1".equals(request.getParameter("ajax"))) {
                    response.setContentType("application/json;charset=UTF-8");
                    String msg = toastMsg == null ? "Đã thêm vào giỏ hàng!" : toastMsg;
                    String json = "{\"ok\":" + toastOk
                            + ",\"cartCount\":" + session.getAttribute("cartCount")
                            + ",\"message\":\"" + msg.replace("\\", "\\\\").replace("\"", "\\\"") + "\"}";
                    response.getWriter().write(json);
                    return;
                }
                if (toastMsg != null) {
                    session.setAttribute("toast_msg", toastMsg);
                    session.setAttribute("toast_msg_json",
                            "\"" + toastMsg.replace("\\", "\\\\").replace("\"", "\\\"") + "\"");
                    session.setAttribute("toast_ok", toastOk);
                }
                String referer = request.getHeader("Referer");
                response.sendRedirect(referer != null && !referer.isEmpty() ? referer : "home");
                return;
            }
            response.sendRedirect("buynow".equals(action) ? "checkout" : "cart");
            return;
        }
        updateCartCount(session, cart);
        double subtotal = 0;
        for (CartItem item : cart) {
            subtotal += item.getSubtotal();
        }
        double shippingFee = data.utils.Constants.shippingFee(subtotal);
        request.setAttribute("subtotal", subtotal);
        request.setAttribute("shippingFee", shippingFee);
        request.setAttribute("grandTotal", subtotal + shippingFee);
        request.setAttribute("lstCategory", Database.getCategoryDao().findAll());
        request.setAttribute("cart", cart);
        request.setAttribute("title", "Giỏ hàng");
        request.getRequestDispatcher("/views/cart.jsp").forward(request, response);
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

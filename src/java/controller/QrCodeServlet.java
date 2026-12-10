/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import data.dao.Database;
import data.utils.MomoQR;
import data.utils.VietQR;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Order;
import model.User;

/**
 * Sinh anh QR VietQR cho trang chuyen khoan: dung thu vien ZXing,
 * noi dung ma la so tai khoan + so tien + noi dung chuyen khoan cua don.
 */
@WebServlet(name = "QrCodeServlet", urlPatterns = {"/qr-code"})
public class QrCodeServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            Order order = Database.getOrderDao().find(id);
            if (order == null || user == null || order.getId_user() != user.getId()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            String payload;
            if ("momo".equals(request.getParameter("type"))) {
                payload = MomoQR.buildPayload((long) order.getTotal(), "KEMLANH " + order.getId());
            } else {
                payload = VietQR.buildPayload((long) order.getTotal(), "KEMLANH " + order.getId());
            }
            BitMatrix matrix = new QRCodeWriter().encode(payload, BarcodeFormat.QR_CODE, 440, 440);
            response.setContentType("image/png");
            MatrixToImageWriter.writeToStream(matrix, "PNG", response.getOutputStream());
        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
        }
    }
}

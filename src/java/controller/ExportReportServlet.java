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
import model.Order;

/**
 * Xuat bao cao danh sach don hang ra file CSV mo duoc bang Excel.
 */
@WebServlet(name = "ExportReportServlet", urlPatterns = {"/admin/export-report"})
public class ExportReportServlet extends HttpServlet {

    private String csv(String s) {
        if (s == null) {
            return "";
        }
        String v = s.replace("\"", "\"\"").replace("\n", " ").replace("\r", " ");
        return "\"" + v + "\"";
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Order> orders = Database.getOrderDao().findAll();
        response.setContentType("text/csv;charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=bao-cao-don-hang.csv");
        try (PrintWriter out = response.getWriter()) {
            out.print("\uFEFF"); // BOM de Excel doc dung tieng Viet
            out.println("Ma don,Ngay dat,Khach hang,So dien thoai,Dia chi,Tong tien,Giam gia,Ma giam,Trang thai,Thanh toan,Trang thai thanh toan");
            double totalRevenue = 0;
            for (Order o : orders) {
                out.println(o.getId() + "," + csv(o.getCreated_at()) + "," + csv(o.getCustomer_name()) + ","
                        + csv(o.getPhone()) + "," + csv(o.getAddress()) + "," + (long) o.getTotal() + ","
                        + (long) o.getDiscount() + "," + csv(o.getCoupon_code()) + "," + csv(o.getStatus()) + ","
                        + csv(o.getPayment_method()) + "," + csv(o.getPayment_status()));
                if (!"CANCELLED".equals(o.getStatus())) {
                    totalRevenue += o.getTotal();
                }
            }
            out.println();
            out.println("Tong doanh thu (khong tinh don da huy),," + (long) totalRevenue);
            out.println("Doanh thu hom nay,," + (long) Database.getOrderDao().revenueToday());
            out.println("Doanh thu thang nay,," + (long) Database.getOrderDao().revenueMonth());
        }
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }
}

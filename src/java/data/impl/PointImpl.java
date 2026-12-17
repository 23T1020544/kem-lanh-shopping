package data.impl;

import data.dao.PointDao;
import data.driver.MySQLDriver;
import data.utils.Constants;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.PointTransaction;

/**
 * Diem tich luy thanh vien: don hoan thanh duoc cong 1 diem moi 10.000d,
 * dung diem tru tien khi thanh toan (1 diem = 1.000d, toi da 50% tien hang).
 *
 * @author tinhl
 */
public class PointImpl implements PointDao {

    public int getBalance(int id_user) {
        String sql = "select points from users where id=?";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, id_user);
            ResultSet rs = sttm.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException ex) {
            System.getLogger(PointImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return 0;
    }

    public List<PointTransaction> findByUser(int id_user) {
        List<PointTransaction> lst = new ArrayList<>();
        String sql = "select * from point_transactions where id_user=? order by id desc limit 20";
        try (Connection con = MySQLDriver.getConnection()) {
            PreparedStatement sttm = con.prepareStatement(sql);
            sttm.setInt(1, id_user);
            ResultSet rs = sttm.executeQuery();
            while (rs.next()) {
                int idOrder = rs.getInt("id_order");
                lst.add(new PointTransaction(rs.getInt("id"), rs.getInt("id_user"),
                        rs.wasNull() ? null : idOrder, rs.getInt("points"),
                        rs.getString("type"), rs.getString("note"), rs.getString("created_at")));
            }
        } catch (SQLException ex) {
            System.getLogger(PointImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return lst;
    }

    public int awardForOrder(int id_order) {
        try (Connection con = MySQLDriver.getConnection()) {
            con.setAutoCommit(false);
            try {
                int id_user = 0;
                double total = 0;
                int already = 0;
                PreparedStatement st = con.prepareStatement(
                        "select id_user, total, points_earned from orders where id=? for update");
                st.setInt(1, id_order);
                ResultSet rs = st.executeQuery();
                if (!rs.next()) {
                    con.rollback();
                    return 0;
                }
                id_user = rs.getInt("id_user");
                total = rs.getDouble("total");
                already = rs.getInt("points_earned");
                if (already > 0) {
                    con.rollback();
                    return 0;
                }
                int earn = (int) (total / Constants.POINTS_EARN_PER_VND);
                if (earn <= 0) {
                    con.rollback();
                    return 0;
                }
                PreparedStatement stOrder = con.prepareStatement(
                        "update orders set points_earned=? where id=?");
                stOrder.setInt(1, earn);
                stOrder.setInt(2, id_order);
                stOrder.executeUpdate();
                PreparedStatement stUser = con.prepareStatement(
                        "update users set points = points + ? where id=?");
                stUser.setInt(1, earn);
                stUser.setInt(2, id_user);
                stUser.executeUpdate();
                PreparedStatement stTx = con.prepareStatement(
                        "insert into point_transactions(id_user, id_order, points, type, note) values(?,?,?,?,?)");
                stTx.setInt(1, id_user);
                stTx.setInt(2, id_order);
                stTx.setInt(3, earn);
                stTx.setString(4, "EARN");
                stTx.setString(5, "Tích điểm đơn hàng #" + id_order);
                stTx.executeUpdate();
                con.commit();
                return earn;
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            System.getLogger(PointImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return 0;
    }

    public void refundForOrder(int id_order) {
        try (Connection con = MySQLDriver.getConnection()) {
            con.setAutoCommit(false);
            try {
                PreparedStatement st = con.prepareStatement(
                        "select id_user, points_used from orders where id=? for update");
                st.setInt(1, id_order);
                ResultSet rs = st.executeQuery();
                if (!rs.next() || rs.getInt("points_used") <= 0) {
                    con.rollback();
                    return;
                }
                int id_user = rs.getInt("id_user");
                int used = rs.getInt("points_used");
                // Chi hoan neu chua co giao dich hoan cho don nay
                PreparedStatement stCheck = con.prepareStatement(
                        "select count(*) from point_transactions where id_order=? and type='REFUND'");
                stCheck.setInt(1, id_order);
                ResultSet rsCheck = stCheck.executeQuery();
                if (rsCheck.next() && rsCheck.getInt(1) > 0) {
                    con.rollback();
                    return;
                }
                PreparedStatement stUser = con.prepareStatement(
                        "update users set points = points + ? where id=?");
                stUser.setInt(1, used);
                stUser.setInt(2, id_user);
                stUser.executeUpdate();
                PreparedStatement stTx = con.prepareStatement(
                        "insert into point_transactions(id_user, id_order, points, type, note) values(?,?,?,?,?)");
                stTx.setInt(1, id_user);
                stTx.setInt(2, id_order);
                stTx.setInt(3, used);
                stTx.setString(4, "REFUND");
                stTx.setString(5, "Hoàn điểm đơn hàng #" + id_order + " đã hủy");
                stTx.executeUpdate();
                con.commit();
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            System.getLogger(PointImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }
}

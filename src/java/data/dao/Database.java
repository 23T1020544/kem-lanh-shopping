/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package data.dao;

import data.impl.CategoryImpl;
import data.impl.ContactImpl;
import data.impl.CouponImpl;
import data.impl.OrderImpl;
import data.impl.ProductImpl;
import data.impl.ReviewImpl;
import data.impl.ServiceReviewImpl;
import data.impl.PointImpl;
import data.impl.NotificationImpl;
import data.impl.UserImpl;
import data.impl.WishlistImpl;

/**
 *
 * @author tinhl
 */
public class Database {
    public static CategoryDao getCategoryDao(){
        return new CategoryImpl();
    }

    public static ProductDao getProductDao(){
        return new ProductImpl();
    }
    public static UserDao getUserDao(){
        return new UserImpl();
    }
    public static OrderDao getOrderDao(){
        return new OrderImpl();
    }
    public static ReviewDao getReviewDao(){
        return new ReviewImpl();
    }
    public static CouponDao getCouponDao(){
        return new CouponImpl();
    }
    public static WishlistDao getWishlistDao(){
        return new WishlistImpl();
    }
    public static ContactDao getContactDao(){
        return new ContactImpl();
    }
    public static ServiceReviewDao getServiceReviewDao(){
        return new ServiceReviewImpl();
    }
    public static PointDao getPointDao(){
        return new PointImpl();
    }
    public static NotificationDao getNotificationDao(){
        return new NotificationImpl();
    }
}

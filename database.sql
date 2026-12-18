-- =============================================================
-- Database: kem_lanh_shopping - Website mua ban kem lanh
-- JSP/Servlet/MySQL - Import file nay trong phpMyAdmin (XAMPP)
-- =============================================================
CREATE DATABASE IF NOT EXISTS kem_lanh_shopping CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE kem_lanh_shopping;
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS notifications; DROP TABLE IF EXISTS point_transactions; DROP TABLE IF EXISTS service_reviews; DROP TABLE IF EXISTS contacts; DROP TABLE IF EXISTS wishlists; DROP TABLE IF EXISTS reviews; DROP TABLE IF EXISTS coupons; DROP TABLE IF EXISTS order_details; DROP TABLE IF EXISTS orders; DROP TABLE IF EXISTS products; DROP TABLE IF EXISTS categories; DROP TABLE IF EXISTS users;
SET FOREIGN_KEY_CHECKS = 1;
CREATE TABLE users (
  id INT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(100) NOT NULL,
  email VARCHAR(100) NOT NULL UNIQUE,
  phone VARCHAR(15) NOT NULL UNIQUE,
  password VARCHAR(100) NOT NULL,
  role VARCHAR(20) NOT NULL DEFAULT 'user',
  address VARCHAR(255),
  status TINYINT(1) NOT NULL DEFAULT 1,
  points INT NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE categories (
  id INT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE products (
  id INT PRIMARY KEY AUTO_INCREMENT,
  id_category INT NOT NULL,
  image VARCHAR(255),
  name VARCHAR(200) NOT NULL,
  price DOUBLE NOT NULL,
  quantity INT NOT NULL DEFAULT 0,
  status TINYINT(1) NOT NULL DEFAULT 1,
  description TEXT,
  ingredients TEXT,
  CONSTRAINT fk_products_category FOREIGN KEY (id_category) REFERENCES categories(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE orders (
  id INT PRIMARY KEY AUTO_INCREMENT,
  id_user INT NOT NULL,
  customer_name VARCHAR(100) NOT NULL,
  phone VARCHAR(15) NOT NULL,
  address VARCHAR(255) NOT NULL,
  total DOUBLE NOT NULL,
  discount DOUBLE NOT NULL DEFAULT 0,
  coupon_code VARCHAR(50) NULL,
  points_used INT NOT NULL DEFAULT 0,
  points_earned INT NOT NULL DEFAULT 0,
  status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
  payment_method VARCHAR(20) NOT NULL DEFAULT 'COD',
  payment_status VARCHAR(20) NOT NULL DEFAULT 'UNPAID',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_orders_user FOREIGN KEY (id_user) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE order_details (
  id INT PRIMARY KEY AUTO_INCREMENT,
  id_order INT NOT NULL,
  id_product INT NOT NULL,
  product_name VARCHAR(200) NOT NULL,
  price DOUBLE NOT NULL,
  quantity INT NOT NULL,
  CONSTRAINT fk_details_order FOREIGN KEY (id_order) REFERENCES orders(id) ON DELETE CASCADE,
  CONSTRAINT fk_details_product FOREIGN KEY (id_product) REFERENCES products(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
-- Categories (10)
INSERT INTO categories (id, name) VALUES (1,'Kem que'),
(2,'Kem ốc quế'),
(3,'Kem hộp'),
(4,'Kem ly'),
(5,'Kem tươi'),
(6,'Kem trái cây'),
(7,'Kem socola'),
(8,'Kem matcha'),
(9,'Kem sầu riêng'),
(10,'Combo kem');
-- Users (32) - mat khau mau: admin=admin123, khach=123456
INSERT INTO users (id, name, email, phone, password, role) VALUES (1,'Quản Trị Viên','admin@kemlanh.vn','0901000001','$2a$10$pZHtgRRa504R4qWfBFBBoue5n2kGNR/8kT0D3WmMcXaY0IqLeqxkG','admin'),
(2,'Nguyễn Quản Lý','quanly@kemlanh.vn','0901000002','$2a$10$pZHtgRRa504R4qWfBFBBoue5n2kGNR/8kT0D3WmMcXaY0IqLeqxkG','admin'),
(3,'Nguyễn Văn An','khach3@gmail.com','0910000411','$2a$10$yLVjREMfRkJ4BPdiXYbCSuI8fiY7cYxJlqsnj7O2cyhXx.FmuBwt2','user'),
(4,'Trần Thị Bình','khach4@gmail.com','0910000548','$2a$10$yLVjREMfRkJ4BPdiXYbCSuI8fiY7cYxJlqsnj7O2cyhXx.FmuBwt2','user'),
(5,'Lê Văn Chi','khach5@gmail.com','0910000685','$2a$10$yLVjREMfRkJ4BPdiXYbCSuI8fiY7cYxJlqsnj7O2cyhXx.FmuBwt2','user'),
(6,'Phạm Thị Dũng','khach6@gmail.com','0910000822','$2a$10$yLVjREMfRkJ4BPdiXYbCSuI8fiY7cYxJlqsnj7O2cyhXx.FmuBwt2','user'),
(7,'Hoàng Văn Em','khach7@gmail.com','0910000959','$2a$10$yLVjREMfRkJ4BPdiXYbCSuI8fiY7cYxJlqsnj7O2cyhXx.FmuBwt2','user'),
(8,'Vũ Thị Phúc','khach8@gmail.com','0910001096','$2a$10$yLVjREMfRkJ4BPdiXYbCSuI8fiY7cYxJlqsnj7O2cyhXx.FmuBwt2','user'),
(9,'Đặng Văn Giang','khach9@gmail.com','0910001233','$2a$10$yLVjREMfRkJ4BPdiXYbCSuI8fiY7cYxJlqsnj7O2cyhXx.FmuBwt2','user'),
(10,'Bùi Thị Hà','khach10@gmail.com','0910001370','$2a$10$yLVjREMfRkJ4BPdiXYbCSuI8fiY7cYxJlqsnj7O2cyhXx.FmuBwt2','user'),
(11,'Đỗ Văn Hùng','khach11@gmail.com','0910001507','$2a$10$yLVjREMfRkJ4BPdiXYbCSuI8fiY7cYxJlqsnj7O2cyhXx.FmuBwt2','user'),
(12,'Hồ Thị Khánh','khach12@gmail.com','0910001644','$2a$10$yLVjREMfRkJ4BPdiXYbCSuI8fiY7cYxJlqsnj7O2cyhXx.FmuBwt2','user'),
(13,'Ngô Văn Linh','khach13@gmail.com','0910001781','$2a$10$yLVjREMfRkJ4BPdiXYbCSuI8fiY7cYxJlqsnj7O2cyhXx.FmuBwt2','user'),
(14,'Dương Thị Minh','khach14@gmail.com','0910001918','$2a$10$yLVjREMfRkJ4BPdiXYbCSuI8fiY7cYxJlqsnj7O2cyhXx.FmuBwt2','user'),
(15,'Lý Văn Ngọc','khach15@gmail.com','0910002055','$2a$10$yLVjREMfRkJ4BPdiXYbCSuI8fiY7cYxJlqsnj7O2cyhXx.FmuBwt2','user'),
(16,'Trịnh Thị Phát','khach16@gmail.com','0910002192','$2a$10$yLVjREMfRkJ4BPdiXYbCSuI8fiY7cYxJlqsnj7O2cyhXx.FmuBwt2','user'),
(17,'Phan Văn Quỳnh','khach17@gmail.com','0910002329','$2a$10$yLVjREMfRkJ4BPdiXYbCSuI8fiY7cYxJlqsnj7O2cyhXx.FmuBwt2','user'),
(18,'Mai Thị Sơn','khach18@gmail.com','0910002466','$2a$10$yLVjREMfRkJ4BPdiXYbCSuI8fiY7cYxJlqsnj7O2cyhXx.FmuBwt2','user'),
(19,'Nguyễn Văn Trang','khach19@gmail.com','0910002603','$2a$10$yLVjREMfRkJ4BPdiXYbCSuI8fiY7cYxJlqsnj7O2cyhXx.FmuBwt2','user'),
(20,'Trần Thị Tuấn','khach20@gmail.com','0910002740','$2a$10$yLVjREMfRkJ4BPdiXYbCSuI8fiY7cYxJlqsnj7O2cyhXx.FmuBwt2','user'),
(21,'Lê Văn Uyên','khach21@gmail.com','0910002877','$2a$10$yLVjREMfRkJ4BPdiXYbCSuI8fiY7cYxJlqsnj7O2cyhXx.FmuBwt2','user'),
(22,'Phạm Thị Vinh','khach22@gmail.com','0910003014','$2a$10$yLVjREMfRkJ4BPdiXYbCSuI8fiY7cYxJlqsnj7O2cyhXx.FmuBwt2','user'),
(23,'Hoàng Văn Xuân','khach23@gmail.com','0910003151','$2a$10$yLVjREMfRkJ4BPdiXYbCSuI8fiY7cYxJlqsnj7O2cyhXx.FmuBwt2','user'),
(24,'Vũ Thị Yến','khach24@gmail.com','0910003288','$2a$10$yLVjREMfRkJ4BPdiXYbCSuI8fiY7cYxJlqsnj7O2cyhXx.FmuBwt2','user'),
(25,'Đặng Văn Đạt','khach25@gmail.com','0910003425','$2a$10$yLVjREMfRkJ4BPdiXYbCSuI8fiY7cYxJlqsnj7O2cyhXx.FmuBwt2','user'),
(26,'Bùi Thị Hương','khach26@gmail.com','0910003562','$2a$10$yLVjREMfRkJ4BPdiXYbCSuI8fiY7cYxJlqsnj7O2cyhXx.FmuBwt2','user'),
(27,'Đỗ Văn Long','khach27@gmail.com','0910003699','$2a$10$yLVjREMfRkJ4BPdiXYbCSuI8fiY7cYxJlqsnj7O2cyhXx.FmuBwt2','user'),
(28,'Hồ Thị Thảo','khach28@gmail.com','0910003836','$2a$10$yLVjREMfRkJ4BPdiXYbCSuI8fiY7cYxJlqsnj7O2cyhXx.FmuBwt2','user'),
(29,'Ngô Văn Nam','khach29@gmail.com','0910003973','$2a$10$yLVjREMfRkJ4BPdiXYbCSuI8fiY7cYxJlqsnj7O2cyhXx.FmuBwt2','user'),
(30,'Dương Thị Vy','khach30@gmail.com','0910004110','$2a$10$yLVjREMfRkJ4BPdiXYbCSuI8fiY7cYxJlqsnj7O2cyhXx.FmuBwt2','user'),
(31,'Lý Văn Khoa','khach31@gmail.com','0910004247','$2a$10$yLVjREMfRkJ4BPdiXYbCSuI8fiY7cYxJlqsnj7O2cyhXx.FmuBwt2','user'),
(32,'Trịnh Thị Duyên','khach32@gmail.com','0910004384','$2a$10$yLVjREMfRkJ4BPdiXYbCSuI8fiY7cYxJlqsnj7O2cyhXx.FmuBwt2','user');
-- Products (80)
INSERT INTO products (id, id_category, image, name, price, quantity, status, description, ingredients) VALUES (1,1,'kem-que-9.jpg','Kem que socola sữa',57000,33,1,'Kem que socola sữa thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Sữa tươi, kem sữa, socola, bột cacao, đường, sữa bột'),
(2,1,'kem-que-8.jpg','Kem que đậu xanh',102000,46,1,'Kem que đậu xanh thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Sữa tươi, đậu xanh, nước cốt dừa, đường, kem sữa'),
(3,1,'kem-que-3.jpg','Kem que khoai môn',147000,59,1,'Kem que khoai môn thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Sữa tươi, khoai môn, nước cốt dừa, đường, kem sữa'),
(4,1,'kem-que-5.jpg','Kem que dâu sữa',52000,72,1,'Kem que dâu sữa thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Sữa tươi, dâu tây, kem sữa, đường, sữa đặc'),
(5,1,'kem-que-7.jpg','Kem que chanh dây',97000,85,1,'Kem que chanh dây thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Chanh dây tươi, sữa tươi, đường, kem sữa, nước cốt chanh dây'),
(6,1,'kem-que-4.jpg','Kem que việt quất',142000,98,1,'Kem que việt quất thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Việt quất tươi, sữa tươi, kem sữa, đường, sữa chua'),
(7,1,'kem-que-2.jpg','Kem que mâm xôi',47000,111,1,'Kem que mâm xôi thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Mâm xôi tươi, sữa tươi, kem sữa, đường'),
(8,1,'kem-que-6.jpg','Kem que dâu tây',92000,124,1,'Kem que dâu tây thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Dâu tây tươi, sữa tươi, kem sữa, đường, sữa đặc'),
(9,2,'kem-oc-que-2.jpg','Kem ốc quế vani',137000,137,1,'Kem ốc quế vani thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Bánh ốc quế giòn, sữa tươi, kem sữa, vani tự nhiên, đường'),
(10,2,'kem-oc-que-1.jpg','Kem ốc quế socola',42000,150,1,'Kem ốc quế socola thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Bánh ốc quế giòn, sữa tươi, socola, bột cacao, kem sữa, đường'),
(11,2,'kem-oc-que-9.jpg','Kem ốc quế dâu',87000,163,1,'Kem ốc quế dâu thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Bánh ốc quế giòn, dâu tây, sữa tươi, kem sữa, đường'),
(12,2,'kem-oc-que-6.jpg','Kem ốc quế cầu vồng',132000,176,1,'Kem ốc quế cầu vồng thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Bánh ốc quế giòn, sữa tươi, kem sữa, cốm màu, vani, đường'),
(13,2,'kem-oc-que-4.jpg','Kem ốc quế cookies',37000,189,1,'Kem ốc quế cookies thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Bánh ốc quế giòn, bánh quy cookies, sữa tươi, kem sữa, đường'),
(14,2,'kem-oc-que-7.jpg','Kem ốc quế caramel muối',82000,22,1,'Kem ốc quế caramel muối thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Bánh ốc quế giòn, sữa tươi, kem sữa, caramel, muối biển, đường nâu'),
(15,2,'kem-oc-que-8.jpg','Kem ốc quế tiramisu',127000,35,1,'Kem ốc quế tiramisu thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Bánh ốc quế giòn, phô mai mascarpone, cà phê, bột cacao, sữa tươi, kem sữa'),
(16,2,'kem-oc-que-5.jpg','Kem ốc quế cốm màu',32000,48,1,'Kem ốc quế cốm màu thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Bánh ốc quế giòn, sữa tươi, kem sữa, cốm màu, vani, đường'),
(17,3,'kem-hop-7.jpg','Kem hộp vani 500ml',137000,61,0,'Kem hộp vani 500ml thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Sữa tươi, kem sữa, vani tự nhiên, đường, lòng đỏ trứng'),
(18,3,'kem-hop-10.jpg','Kem hộp socola 500ml',182000,74,1,'Kem hộp socola 500ml thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Sữa tươi, socola, bột cacao, kem sữa, đường'),
(19,3,'kem-hop-9.jpg','Kem hộp dâu 900ml',87000,87,1,'Kem hộp dâu 900ml thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Sữa tươi, dâu tây tươi, kem sữa, đường, sữa đặc'),
(20,3,'kem-hop-3.jpg','Kem hộp vị cam 500ml',132000,100,1,'Kem hộp vị cam 500ml thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Sữa tươi, cam tươi, nước cốt cam, kem sữa, đường'),
(21,3,'kem-hop-6.jpg','Kem hộp vani 900ml',177000,113,1,'Kem hộp vani 900ml thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Sữa tươi, kem sữa, vani tự nhiên, đường, lòng đỏ trứng'),
(22,3,'kem-hop-1.jpg','Kem hộp trà xanh 500ml',82000,126,1,'Kem hộp trà xanh 500ml thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Sữa tươi, bột trà xanh matcha, kem sữa, đường'),
(23,3,'kem-hop-8.jpg','Kem hộp caramel muối 500ml',127000,139,1,'Kem hộp caramel muối 500ml thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Sữa tươi, kem sữa, caramel, muối biển, đường nâu'),
(24,3,'kem-hop-4.jpg','Kem hộp bạc hà socola chip',172000,152,1,'Kem hộp bạc hà socola chip thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Sữa tươi, lá bạc hà, socola chip, kem sữa, đường'),
(25,4,'kem-ly-6.jpg','Kem ly sundae socola',37000,165,1,'Kem ly sundae socola thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Kem vani, sốt socola, sữa tươi, kem tươi, đậu phộng rang'),
(26,4,'kem-ly-8.jpg','Kem ly sundae dâu tây',82000,178,1,'Kem ly sundae dâu tây thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Kem vani, sốt dâu tây, dâu tây tươi, sữa tươi, kem tươi'),
(27,4,'kem-ly-2.jpg','Kem ly caramel hạt dẻ',127000,191,1,'Kem ly caramel hạt dẻ thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Kem vani, sốt caramel, hạt dẻ, sữa tươi, kem tươi'),
(28,4,'kem-ly-3.jpg','Kem ly sữa lắc dâu',32000,24,1,'Kem ly sữa lắc dâu thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Sữa tươi, kem dâu, dâu tây tươi, sữa đặc, kem tươi'),
(29,4,'kem-ly-9.jpg','Kem ly trái cây nhiệt đới',77000,37,1,'Kem ly trái cây nhiệt đới thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Kem vani, xoài, chanh dây, dứa, sữa tươi, kem tươi'),
(30,4,'kem-ly-5.jpg','Kem ly tiramisu',122000,50,1,'Kem ly tiramisu thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Phô mai mascarpone, cà phê, bột cacao, bánh ladyfinger, kem tươi, sữa tươi'),
(31,4,'kem-ly-7.jpg','Kem ly việt quất phô mai',167000,63,1,'Kem ly việt quất phô mai thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Việt quất tươi, phô mai, sữa tươi, kem sữa, bánh quy vụn'),
(32,4,'kem-ly-4.jpg','Kem ly oreo crumble',72000,76,1,'Kem ly oreo crumble thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Bánh Oreo, kem vani, sữa tươi, kem tươi, sốt socola'),
(33,5,'kem-tuoi-6.jpg','Kem tươi vani Pháp',117000,89,1,'Kem tươi vani Pháp thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Kem sữa tươi, sữa tươi, vani Pháp, lòng đỏ trứng, đường'),
(34,5,'kem-tuoi-8.jpg','Kem tươi sữa Hokkaido',162000,102,0,'Kem tươi sữa Hokkaido thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Sữa Hokkaido, kem sữa tươi, đường, sữa đặc'),
(35,5,'kem-tuoi-4.jpg','Kem tươi vani dâu',67000,115,1,'Kem tươi vani dâu thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Kem sữa tươi, vani, dâu tây tươi, sữa tươi, đường'),
(36,5,'kem-tuoi-1.jpg','Kem tươi yogurt dâu',112000,128,1,'Kem tươi yogurt dâu thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Sữa chua, dâu tây tươi, kem sữa, sữa tươi, mật ong'),
(37,5,'kem-que-1.jpg','Kem tươi việt quất',157000,141,1,'Kem tươi việt quất thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Kem sữa tươi, việt quất tươi, sữa tươi, đường'),
(38,5,'kem-tuoi-3.jpg','Kem tươi cà phê sữa',62000,154,1,'Kem tươi cà phê sữa thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Kem sữa tươi, cà phê, sữa đặc, sữa tươi, đường'),
(39,5,'kem-tuoi-5.jpg','Kem tươi mè đen',107000,167,1,'Kem tươi mè đen thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Kem sữa tươi, mè đen rang, sữa tươi, đường, sữa bột'),
(40,5,'kem-tuoi-7.jpg','Kem tươi khoai môn',152000,180,1,'Kem tươi khoai môn thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Kem sữa tươi, khoai môn, nước cốt dừa, sữa tươi, đường'),
(41,6,'kem-trai-cay-7.jpg','Kem trái cây xoài',37000,193,1,'Kem trái cây xoài thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Xoài chín tươi, sữa tươi, đường, nước cốt xoài'),
(42,6,'kem-trai-cay-6.jpg','Kem trái cây chanh leo',82000,26,1,'Kem trái cây chanh leo thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Chanh leo tươi, sữa tươi, đường, nước cốt chanh leo'),
(43,6,'kem-trai-cay-5.jpg','Kem trái cây dưa hấu',127000,39,1,'Kem trái cây dưa hấu thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Dưa hấu tươi, sữa tươi, đường, nước cốt dưa hấu'),
(44,6,'kem-trai-cay-9.jpg','Kem trái cây thanh long đỏ',32000,52,1,'Kem trái cây thanh long đỏ thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Thanh long đỏ tươi, sữa tươi, đường'),
(45,6,'kem-trai-cay-4.jpg','Kem trái cây dâu',77000,65,1,'Kem trái cây dâu thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Dâu tây tươi, sữa tươi, sữa chua, đường'),
(46,6,'kem-trai-cay-1.jpg','Kem trái cây dâu tây',122000,78,1,'Kem trái cây dâu tây thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Dâu tây tươi, sữa tươi, kem sữa, đường'),
(47,6,'kem-trai-cay-2.jpg','Kem trái cây dừa',27000,91,1,'Kem trái cây dừa thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Dừa tươi, nước cốt dừa, cơm dừa, sữa tươi, đường'),
(48,6,'kem-trai-cay-8.jpg','Kem trái cây hỗn hợp nhiệt đới',72000,104,1,'Kem trái cây hỗn hợp nhiệt đới thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Xoài, chanh dây, dứa, dừa tươi, sữa tươi, đường'),
(49,7,'kem-socola-3.jpg','Kem socola Bỉ 70%',117000,117,1,'Kem socola Bỉ 70% thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Socola Bỉ 70% cacao, sữa tươi, kem sữa, đường, bột cacao'),
(50,7,'kem-socola-5.jpg','Kem socola hạt phỉ',22000,130,1,'Kem socola hạt phỉ thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Socola, hạt phỉ rang, sữa tươi, kem sữa, đường'),
(51,7,'kem-socola-9.jpg','Kem socola đen không đường',67000,143,0,'Kem socola đen không đường thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Socola đen, bột cacao nguyên chất, sữa tươi, kem sữa, chất tạo ngọt stevia'),
(52,7,'kem-socola-8.jpg','Kem socola sữa hạnh nhân',112000,156,1,'Kem socola sữa hạnh nhân thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Socola sữa, hạnh nhân, sữa tươi, kem sữa, đường'),
(53,7,'kem-socola-10.jpg','Kem socola waffle',17000,169,1,'Kem socola waffle thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Socola, bánh waffle, sữa tươi, kem sữa, đường'),
(54,7,'kem-socola-6.jpg','Kem socola caramel',62000,182,1,'Kem socola caramel thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Socola, caramel, sữa tươi, kem sữa, đường nâu'),
(55,7,'kem-socola-4.jpg','Kem socola marshmallow',107000,195,1,'Kem socola marshmallow thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Socola, marshmallow, sữa tươi, kem sữa, đường'),
(56,7,'kem-socola-7.jpg','Kem socola oreo',12000,28,1,'Kem socola oreo thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Socola, bánh Oreo, sữa tươi, kem sữa, đường'),
(57,8,'kem-matcha-5.jpg','Kem matcha Uji Nhật',57000,41,1,'Kem matcha Uji Nhật thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Bột matcha Uji Nhật Bản, sữa tươi, kem sữa, đường'),
(58,8,'kem-matcha-7.jpg','Kem matcha sữa tươi',102000,54,1,'Kem matcha sữa tươi thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Bột matcha, sữa tươi, kem sữa, đường, sữa đặc'),
(59,8,'kem-matcha-6.jpg','Kem matcha đậu đỏ',147000,67,1,'Kem matcha đậu đỏ thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Bột matcha, đậu đỏ, sữa tươi, kem sữa, đường'),
(60,8,'kem-matcha-3.jpg','Kem matcha socola trắng',52000,80,1,'Kem matcha socola trắng thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Bột matcha, socola trắng, sữa tươi, kem sữa, đường'),
(61,8,'kem-matcha-8.jpg','Kem matcha dừa',97000,93,1,'Kem matcha dừa thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Bột matcha, nước cốt dừa, cơm dừa, sữa tươi, đường'),
(62,8,'kem-matcha-9.jpg','Kem matcha phô mai',142000,106,1,'Kem matcha phô mai thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Bột matcha, phô mai, sữa tươi, kem sữa, đường'),
(63,8,'kem-matcha-10.jpg','Kem matcha trà rang houjicha',47000,119,1,'Kem matcha trà rang houjicha thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Bột trà rang houjicha, bột matcha, sữa tươi, kem sữa, đường'),
(64,8,'kem-matcha-4.jpg','Kem matcha việt quất',92000,132,1,'Kem matcha việt quất thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Bột matcha, việt quất tươi, sữa tươi, kem sữa, đường'),
(65,9,'kem-sau-rieng-4.jpg','Kem sầu riêng Monthong',137000,145,1,'Kem sầu riêng Monthong thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Sầu riêng Monthong tươi, sữa tươi, kem sữa, đường'),
(66,9,'kem-sau-rieng-3.jpg','Kem sầu riêng Ri6',42000,158,1,'Kem sầu riêng Ri6 thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Sầu riêng Ri6 tươi, sữa tươi, kem sữa, đường'),
(67,9,'kem-sau-rieng-9.jpg','Kem sầu riêng sữa dừa',87000,171,1,'Kem sầu riêng sữa dừa thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Sầu riêng tươi, nước cốt dừa, sữa tươi, kem sữa, đường'),
(68,9,'kem-sau-rieng-5.jpg','Kem sầu riêng khoai môn',132000,184,0,'Kem sầu riêng khoai môn thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Sầu riêng tươi, khoai môn, sữa tươi, nước cốt dừa, đường'),
(69,9,'kem-sau-rieng-8.jpg','Kem sầu riêng crepe xoài',37000,197,1,'Kem sầu riêng crepe xoài thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Sầu riêng tươi, bánh crepe, xoài chín, kem tươi, sữa tươi'),
(70,9,'kem-sau-rieng-10.jpg','Kem sầu riêng hộp đặc biệt',82000,30,1,'Kem sầu riêng hộp đặc biệt thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Sầu riêng tươi chọn lọc, sữa tươi, kem sữa, đường, nước cốt dừa'),
(71,9,'kem-sau-rieng-6.jpg','Kem sầu riêng Musang King',127000,43,1,'Kem sầu riêng Musang King thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Sầu riêng Musang King tươi, sữa tươi, kem sữa, đường'),
(72,9,'kem-sau-rieng-11.jpg','Kem sầu riêng tươi',32000,56,1,'Kem sầu riêng tươi thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Sầu riêng tươi, sữa tươi, kem sữa, đường'),
(73,10,'kem-combo-8.jpg','Combo kem 3 vị cho 2 người',227000,69,1,'Combo kem 3 vị cho 2 người thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Kem vani, kem socola, kem dâu, sữa tươi, kem sữa, đường'),
(74,10,'kem-combo-4.jpg','Combo kem 6 vị cho 4 người',272000,82,1,'Combo kem 6 vị cho 4 người thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Kem vani, kem socola, kem dâu, kem matcha, kem khoai môn, kem sầu riêng, sữa tươi, kem sữa'),
(75,10,'kem-combo-6.jpg','Combo kem hộp nhiều vị',177000,95,1,'Combo kem hộp nhiều vị thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Kem hộp vani, kem hộp socola, kem hộp dâu, sữa tươi, kem sữa'),
(76,10,'kem-combo-5.jpg','Combo ốc quế gia đình',222000,108,1,'Combo ốc quế gia đình thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Bánh ốc quế giòn, kem vani, kem socola, kem dâu, sữa tươi, kem sữa'),
(77,10,'kem-combo-7.jpg','Combo kem hộp đôi',267000,121,1,'Combo kem hộp đôi thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Kem hộp vani, kem hộp socola, sữa tươi, kem sữa, đường'),
(78,10,'kem-combo-3.jpg','Combo sinh nhật kem lạnh',172000,134,1,'Combo sinh nhật kem lạnh thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Kem vani, kem socola, kem dâu, cốm màu, sữa tươi, kem sữa'),
(79,10,'kem-hop-2.jpg','Combo kem cốm màu',217000,147,1,'Combo kem cốm màu thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Kem vani, cốm màu, sữa tươi, kem sữa, đường'),
(80,10,'kem-combo-1.jpg','Combo kem dâu tây',262000,160,1,'Combo kem dâu tây thơm béo, mát lạnh, làm từ nguyên liệu tươi, bảo quản ở -18 độ C. Giao nhanh trong hộp giữ lạnh.','Kem dâu tây, dâu tây tươi, sữa tươi, kem sữa, đường');
-- Orders (44)
INSERT INTO orders (id, id_user, customer_name, phone, address, total, status, payment_method, payment_status, created_at) VALUES (1,3,'Nguyễn Văn An','0910000411','Số 10 đường Lê Lợi, TP. Huế',508000,'PENDING','BANK_TRANSFER','UNPAID','2026-08-01 09:10:00'),
(2,10,'Bùi Thị Hà','0910001370','Số 11 đường Lê Lợi, TP. Huế',328000,'CONFIRMED','COD','UNPAID','2026-08-04 09:11:00'),
(3,17,'Phan Văn Quỳnh','0910002329','Số 12 đường Lê Lợi, TP. Huế',706000,'SHIPPING','COD','UNPAID','2026-08-07 09:12:00'),
(4,24,'Vũ Thị Yến','0910003288','Số 13 đường Lê Lợi, TP. Huế',164000,'COMPLETED','BANK_TRANSFER','PAID','2026-08-10 09:13:00'),
(5,31,'Lý Văn Khoa','0910004247','Số 14 đường Lê Lợi, TP. Huế',378000,'COMPLETED','COD','UNPAID','2026-08-13 09:14:00'),
(6,8,'Vũ Thị Phúc','0910001096','Số 15 đường Lê Lợi, TP. Huế',842000,'CANCELLED','COD','UNPAID','2026-08-16 09:15:00'),
(7,15,'Lý Văn Ngọc','0910002055','Số 16 đường Lê Lợi, TP. Huế',156000,'PENDING','BANK_TRANSFER','PAID','2026-08-19 09:16:00'),
(8,22,'Phạm Thị Vinh','0910003014','Số 17 đường Lê Lợi, TP. Huế',656000,'CONFIRMED','COD','UNPAID','2026-08-22 09:17:00'),
(9,29,'Ngô Văn Nam','0910003973','Số 18 đường Lê Lợi, TP. Huế',1156000,'SHIPPING','COD','UNPAID','2026-08-25 09:18:00'),
(10,6,'Phạm Thị Dũng','0910000822','Số 19 đường Lê Lợi, TP. Huế',104000,'COMPLETED','BANK_TRANSFER','PAID','2026-08-01 09:19:00'),
(11,13,'Ngô Văn Linh','0910001781','Số 20 đường Lê Lợi, TP. Huế',178000,'COMPLETED','COD','UNPAID','2026-09-04 09:20:00'),
(12,20,'Trần Thị Tuấn','0910002740','Số 21 đường Lê Lợi, TP. Huế',365000,'CANCELLED','COD','UNPAID','2026-09-07 09:21:00'),
(13,27,'Đỗ Văn Long','0910003699','Số 22 đường Lê Lợi, TP. Huế',306000,'PENDING','BANK_TRANSFER','UNPAID','2026-09-10 09:22:00'),
(14,4,'Trần Thị Bình','0910000548','Số 23 đường Lê Lợi, TP. Huế',668000,'CONFIRMED','COD','UNPAID','2026-09-13 09:23:00'),
(15,11,'Đỗ Văn Hùng','0910001507','Số 24 đường Lê Lợi, TP. Huế',1150000,'SHIPPING','COD','UNPAID','2026-09-16 09:24:00'),
(16,18,'Mai Thị Sơn','0910002466','Số 25 đường Lê Lợi, TP. Huế',128000,'COMPLETED','BANK_TRANSFER','PAID','2026-09-19 09:25:00'),
(17,25,'Đặng Văn Đạt','0910003425','Số 26 đường Lê Lợi, TP. Huế',244000,'COMPLETED','COD','UNPAID','2026-09-22 09:26:00'),
(18,32,'Trịnh Thị Duyên','0910004384','Số 27 đường Lê Lợi, TP. Huế',456000,'CANCELLED','COD','UNPAID','2026-09-25 09:27:00'),
(19,9,'Đặng Văn Giang','0910001233','Số 28 đường Lê Lợi, TP. Huế',396000,'PENDING','BANK_TRANSFER','PAID','2026-09-01 09:28:00'),
(20,16,'Trịnh Thị Phát','0910002192','Số 29 đường Lê Lợi, TP. Huế',154000,'CONFIRMED','COD','UNPAID','2026-09-04 09:29:00'),
(21,23,'Hoàng Văn Xuân','0910003151','Số 30 đường Lê Lợi, TP. Huế',1036000,'SHIPPING','COD','UNPAID','2026-10-07 09:30:00'),
(22,30,'Dương Thị Vy','0910004110','Số 31 đường Lê Lợi, TP. Huế',648000,'COMPLETED','BANK_TRANSFER','PAID','2026-10-10 09:31:00'),
(23,7,'Hoàng Văn Em','0910000959','Số 32 đường Lê Lợi, TP. Huế',436000,'COMPLETED','COD','UNPAID','2026-10-13 09:32:00'),
(24,14,'Dương Thị Minh','0910001918','Số 33 đường Lê Lợi, TP. Huế',282000,'CANCELLED','COD','UNPAID','2026-10-16 09:33:00'),
(25,21,'Lê Văn Uyên','0910002877','Số 34 đường Lê Lợi, TP. Huế',348000,'PENDING','BANK_TRANSFER','UNPAID','2026-10-19 09:34:00'),
(26,28,'Hồ Thị Thảo','0910003836','Số 35 đường Lê Lợi, TP. Huế',375000,'CONFIRMED','COD','UNPAID','2026-10-22 09:35:00'),
(27,5,'Lê Văn Chi','0910000685','Số 36 đường Lê Lợi, TP. Huế',1112000,'SHIPPING','COD','UNPAID','2026-10-25 09:36:00'),
(28,12,'Hồ Thị Khánh','0910001644','Số 37 đường Lê Lợi, TP. Huế',37000,'COMPLETED','BANK_TRANSFER','PAID','2026-10-01 09:37:00'),
(29,19,'Nguyễn Văn Trang','0910002603','Số 38 đường Lê Lợi, TP. Huế',700000,'COMPLETED','COD','UNPAID','2026-10-04 09:38:00'),
(30,26,'Bùi Thị Hương','0910003562','Số 39 đường Lê Lợi, TP. Huế',823000,'CANCELLED','COD','UNPAID','2026-10-07 09:39:00'),
(31,3,'Nguyễn Văn An','0910000411','Số 40 đường Lê Lợi, TP. Huế',122000,'PENDING','BANK_TRANSFER','PAID','2026-11-10 09:40:00'),
(32,10,'Bùi Thị Hà','0910001370','Số 41 đường Lê Lợi, TP. Huế',154000,'CONFIRMED','COD','UNPAID','2026-11-13 09:41:00'),
(33,17,'Phan Văn Quỳnh','0910002329','Số 42 đường Lê Lợi, TP. Huế',808000,'SHIPPING','COD','UNPAID','2026-11-16 09:42:00'),
(34,24,'Vũ Thị Yến','0910003288','Số 43 đường Lê Lợi, TP. Huế',531000,'COMPLETED','BANK_TRANSFER','PAID','2026-11-19 09:43:00'),
(35,31,'Lý Văn Khoa','0910004247','Số 44 đường Lê Lợi, TP. Huế',338000,'COMPLETED','COD','UNPAID','2026-11-22 09:44:00'),
(36,8,'Vũ Thị Phúc','0910001096','Số 45 đường Lê Lợi, TP. Huế',666000,'CANCELLED','COD','UNPAID','2026-11-25 09:45:00'),
(37,15,'Lý Văn Ngọc','0910002055','Số 46 đường Lê Lợi, TP. Huế',516000,'PENDING','BANK_TRANSFER','UNPAID','2026-11-01 09:46:00'),
(38,22,'Phạm Thị Vinh','0910003014','Số 47 đường Lê Lợi, TP. Huế',439000,'CONFIRMED','COD','UNPAID','2026-11-04 09:47:00'),
(39,29,'Ngô Văn Nam','0910003973','Số 48 đường Lê Lợi, TP. Huế',1080000,'SHIPPING','COD','UNPAID','2026-11-07 09:48:00'),
(40,6,'Phạm Thị Dũng','0910000822','Số 49 đường Lê Lợi, TP. Huế',117000,'COMPLETED','BANK_TRANSFER','PAID','2026-11-10 09:49:00'),
(41,13,'Ngô Văn Linh','0910001781','Số 50 đường Lê Lợi, TP. Huế',300000,'COMPLETED','COD','UNPAID','2026-11-13 09:50:00'),
(42,20,'Trần Thị Tuấn','0910002740','Số 51 đường Lê Lợi, TP. Huế',743000,'CANCELLED','COD','UNPAID','2026-11-16 09:51:00'),
(43,27,'Đỗ Văn Long','0910003699','Số 52 đường Lê Lợi, TP. Huế',122000,'PENDING','BANK_TRANSFER','PAID','2026-11-19 09:52:00'),
(44,4,'Trần Thị Bình','0910000548','Số 53 đường Lê Lợi, TP. Huế',134000,'CONFIRMED','COD','UNPAID','2026-11-22 09:53:00');
-- Order details (87)
INSERT INTO order_details (id, id_order, id_product, product_name, price, quantity) VALUES (1,1,15,'Kem ốc quế tiramisu',127000,4),
(2,2,4,'Kem que dâu sữa',52000,2),
(3,2,36,'Kem tươi yogurt dâu',112000,2),
(4,3,32,'Kem ly oreo crumble',72000,3),
(5,3,29,'Kem ly trái cây nhiệt đới',77000,4),
(6,3,18,'Kem hộp socola 500ml',182000,1),
(7,4,14,'Kem ốc quế caramel muối',82000,2),
(8,5,70,'Kem sầu riêng hộp đặc biệt',82000,3),
(9,5,12,'Kem ốc quế cầu vồng',132000,1),
(10,6,76,'Combo ốc quế gia đình',222000,2),
(11,6,55,'Kem socola marshmallow',107000,1),
(12,6,5,'Kem que chanh dây',97000,3),
(13,7,4,'Kem que dâu sữa',52000,3),
(14,8,12,'Kem ốc quế cầu vồng',132000,4),
(15,8,28,'Kem ly sữa lắc dâu',32000,4),
(16,9,30,'Kem ly tiramisu',122000,3),
(17,9,65,'Kem sầu riêng Monthong',137000,2),
(18,9,78,'Combo sinh nhật kem lạnh',172000,3),
(19,10,4,'Kem que dâu sữa',52000,2),
(20,11,72,'Kem sầu riêng tươi',32000,3),
(21,11,26,'Kem ly sundae dâu tây',82000,1),
(22,12,70,'Kem sầu riêng hộp đặc biệt',82000,2),
(23,12,54,'Kem socola caramel',62000,2),
(24,12,29,'Kem ly trái cây nhiệt đới',77000,1),
(25,13,58,'Kem matcha sữa tươi',102000,3),
(26,14,76,'Combo ốc quế gia đình',222000,2),
(27,14,36,'Kem tươi yogurt dâu',112000,2),
(28,15,1,'Kem que socola sữa',57000,4),
(29,15,21,'Kem hộp vani 900ml',177000,4),
(30,15,55,'Kem socola marshmallow',107000,2),
(31,16,44,'Kem trái cây thanh long đỏ',32000,4),
(32,17,36,'Kem tươi yogurt dâu',112000,1),
(33,17,20,'Kem hộp vị cam 500ml',132000,1),
(34,18,28,'Kem ly sữa lắc dâu',32000,2),
(35,18,44,'Kem trái cây thanh long đỏ',32000,2),
(36,18,14,'Kem ốc quế caramel muối',82000,4),
(37,19,12,'Kem ốc quế cầu vồng',132000,3),
(38,20,49,'Kem socola Bỉ 70%',117000,1),
(39,20,13,'Kem ốc quế cookies',37000,1),
(40,21,46,'Kem trái cây dâu tây',122000,3),
(41,21,45,'Kem trái cây dâu',77000,2),
(42,21,78,'Combo sinh nhật kem lạnh',172000,3),
(43,22,34,'Kem tươi sữa Hokkaido',162000,4),
(44,23,6,'Kem que việt quất',142000,1),
(45,23,59,'Kem matcha đậu đỏ',147000,2),
(46,24,69,'Kem sầu riêng crepe xoài',37000,1),
(47,24,16,'Kem ốc quế cốm màu',32000,4),
(48,24,49,'Kem socola Bỉ 70%',117000,1),
(49,25,11,'Kem ốc quế dâu',87000,4),
(50,26,71,'Kem sầu riêng Musang King',127000,1),
(51,26,38,'Kem tươi cà phê sữa',62000,4),
(52,27,80,'Combo kem dâu tây',262000,3),
(53,27,47,'Kem trái cây dừa',27000,2),
(54,27,74,'Combo kem 6 vị cho 4 người',272000,1),
(55,28,25,'Kem ly sundae socola',37000,1),
(56,29,9,'Kem ốc quế vani',137000,2),
(57,29,6,'Kem que việt quất',142000,3),
(58,30,30,'Kem ly tiramisu',122000,4),
(59,30,38,'Kem tươi cà phê sữa',62000,4),
(60,30,11,'Kem ốc quế dâu',87000,1),
(61,31,30,'Kem ly tiramisu',122000,1),
(62,32,13,'Kem ốc quế cookies',37000,1),
(63,32,49,'Kem socola Bỉ 70%',117000,1),
(64,33,36,'Kem tươi yogurt dâu',112000,1),
(65,33,59,'Kem matcha đậu đỏ',147000,4),
(66,33,47,'Kem trái cây dừa',27000,4),
(67,34,21,'Kem hộp vani 900ml',177000,3),
(68,35,48,'Kem trái cây hỗn hợp nhiệt đới',72000,3),
(69,35,46,'Kem trái cây dâu tây',122000,1),
(70,36,27,'Kem ly caramel hạt dẻ',127000,3),
(71,36,35,'Kem tươi vani dâu',67000,3),
(72,36,10,'Kem ốc quế socola',42000,2),
(73,37,78,'Combo sinh nhật kem lạnh',172000,3),
(74,38,22,'Kem hộp trà xanh 500ml',82000,4),
(75,38,69,'Kem sầu riêng crepe xoài',37000,3),
(76,39,32,'Kem ly oreo crumble',72000,3),
(77,39,21,'Kem hộp vani 900ml',177000,4),
(78,39,60,'Kem matcha socola trắng',52000,3),
(79,40,49,'Kem socola Bỉ 70%',117000,1),
(80,41,35,'Kem tươi vani dâu',67000,4),
(81,41,72,'Kem sầu riêng tươi',32000,1),
(82,42,29,'Kem ly trái cây nhiệt đới',77000,3),
(83,42,42,'Kem trái cây chanh leo',82000,4),
(84,42,8,'Kem que dâu tây',92000,2),
(85,43,30,'Kem ly tiramisu',122000,1),
(86,44,5,'Kem que chanh dây',97000,1),
(87,44,41,'Kem trái cây xoài',37000,1);

-- Bang danh gia san pham
CREATE TABLE reviews (
  id INT PRIMARY KEY AUTO_INCREMENT,
  id_user INT NOT NULL,
  id_product INT NOT NULL,
  rating INT NOT NULL,
  comment VARCHAR(500) NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_reviews_user FOREIGN KEY (id_user) REFERENCES users(id),
  CONSTRAINT fk_reviews_product FOREIGN KEY (id_product) REFERENCES products(id) ON DELETE CASCADE,
  CONSTRAINT uq_review_user_product UNIQUE (id_user, id_product)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
-- Bang ma giam gia
CREATE TABLE coupons (
  id INT PRIMARY KEY AUTO_INCREMENT,
  code VARCHAR(50) NOT NULL UNIQUE,
  percent INT NOT NULL,
  min_subtotal DOUBLE NOT NULL DEFAULT 0,
  max_discount DOUBLE NOT NULL DEFAULT 0,
  expiry_date DATE NULL,
  status TINYINT(1) NOT NULL DEFAULT 1,
  usage_limit INT NOT NULL DEFAULT 0,
  used_count INT NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
-- Bang san pham yeu thich
CREATE TABLE wishlists (
  id_user INT NOT NULL,
  id_product INT NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id_user, id_product),
  CONSTRAINT fk_wishlists_user FOREIGN KEY (id_user) REFERENCES users(id),
  CONSTRAINT fk_wishlists_product FOREIGN KEY (id_product) REFERENCES products(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE contacts (
  id INT PRIMARY KEY AUTO_INCREMENT,
  id_user INT NULL,
  id_order INT NULL,
  type VARCHAR(20) NOT NULL DEFAULT 'KHAC',
  name VARCHAR(100) NOT NULL,
  email VARCHAR(100) NOT NULL,
  phone VARCHAR(15),
  message TEXT NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'MOI',
  reply TEXT NULL,
  replied_at TIMESTAMP NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_contacts_user FOREIGN KEY (id_user) REFERENCES users(id),
  CONSTRAINT fk_contacts_order FOREIGN KEY (id_order) REFERENCES orders(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Danh gia chat luong giao hang / dich vu (moi don 1 lan)
CREATE TABLE service_reviews (
  id INT PRIMARY KEY AUTO_INCREMENT,
  id_user INT NOT NULL,
  id_order INT NOT NULL UNIQUE,
  rating INT NOT NULL,
  comment TEXT,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_service_reviews_user FOREIGN KEY (id_user) REFERENCES users(id),
  CONSTRAINT fk_service_reviews_order FOREIGN KEY (id_order) REFERENCES orders(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Lich su diem tich luy thanh vien (EARN cong, USE dung, REFUND hoan khi huy don)
CREATE TABLE point_transactions (
  id INT PRIMARY KEY AUTO_INCREMENT,
  id_user INT NOT NULL,
  id_order INT NULL,
  points INT NOT NULL,
  type VARCHAR(10) NOT NULL,
  note VARCHAR(255),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_point_tx_user FOREIGN KEY (id_user) REFERENCES users(id),
  CONSTRAINT fk_point_tx_order FOREIGN KEY (id_order) REFERENCES orders(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Thong bao trong web cho khach va admin
CREATE TABLE notifications (
  id INT PRIMARY KEY AUTO_INCREMENT,
  id_user INT NOT NULL,
  title VARCHAR(150) NOT NULL,
  message VARCHAR(500),
  link VARCHAR(255),
  is_read TINYINT(1) NOT NULL DEFAULT 0,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_notifications_user FOREIGN KEY (id_user) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Ma giam gia mau
INSERT INTO coupons (id, code, percent, min_subtotal, max_discount, expiry_date, status, usage_limit, used_count) VALUES
(1,'KEM10',10,100000,50000,'2027-12-31',1,200,35),
(2,'KEM20',20,300000,100000,'2027-12-31',1,50,12),
(3,'KEMNGON',15,200000,80000,'2027-06-30',1,100,20),
(4,'KEMMOI15',15,150000,60000,'2027-12-31',1,100,0),
(5,'CUOITUAN20',20,250000,100000,'2027-06-30',1,100,0),
(6,'SINHNHAT25',25,400000,150000,'2027-12-31',1,50,0);

-- Danh gia mau (24)
INSERT INTO reviews (id_user, id_product, rating, comment, created_at) VALUES
(2,65,5,'Kem sầu riêng Monthong béo thơm, vị sầu rất đậm, ăn là ghiền!','2026-11-20 10:15:00'),
(3,65,5,'Đúng chuẩn sầu riêng thật, hộp đầy, giao nhanh còn lạnh nguyên.','2026-11-21 14:02:00'),
(4,65,4,'Ngon, hơi ngọt một chút nhưng thơm nức. Sẽ mua lại.','2026-11-25 09:40:00'),
(5,57,5,'Matcha Uji đậm vị trà, không bị đắng gắt, màu xanh đẹp.','2026-11-19 16:20:00'),
(6,57,4,'Kem mịn, vị matcha rõ. Giá hơi cao nhưng đáng tiền.','2026-11-22 11:11:00'),
(2,49,5,'Socola Bỉ 70% đắng nhẹ rất ngon, con mình mê lắm.','2026-11-18 08:30:00'),
(7,49,5,'Socola đậm chuẩn vị, ăn kèm bánh quy là hết sảy.','2026-11-26 19:45:00'),
(8,11,5,'Ốc quế giòn, kem dâu chua ngọt vừa miệng.','2026-11-20 13:05:00'),
(9,11,4,'Ngon nhưng mau chảy, nên ăn liền khi nhận hàng.','2026-11-23 15:37:00'),
(10,1,5,'Kem que socola sữa thơm béo, giá rẻ mà chất lượng.','2026-11-17 10:50:00'),
(11,25,5,'Kem ly sundae socola sốt đậm, trang trí đẹp mắt.','2026-11-24 20:12:00'),
(12,34,4,'Kem tươi sữa Hokkaido mềm mịn, vị sữa thơm dịu.','2026-11-21 09:26:00'),
(13,41,5,'Xoài chín thơm tự nhiên, không bị mùi hương liệu.','2026-11-25 17:44:00'),
(14,73,5,'Combo 3 vị cho 2 người, vị nào cũng ngon, mua cho cả nhà là hợp.','2026-11-27 12:30:00'),
(15,21,5,'Hộp vani 900ml to, ăn cả tuần chưa hết, vị sữa thơm.','2026-11-19 07:58:00'),
(16,38,4,'Kem tươi cà phê sữa đậm vị cà phê, hợp người lớn.','2026-11-22 21:03:00'),
(17,70,5,'Sầu riêng hộp đặc biệt béo ngậy, thơm hơn mong đợi.','2026-11-26 08:19:00'),
(18,5,4,'Kem que chanh dây chua thanh mát, ăn giải nhiệt tốt.','2026-11-20 18:41:00'),
(19,45,5,'Kem trái cây dâu chua ngọt tự nhiên, nhiều dâu thật.','2026-11-23 13:29:00'),
(20,30,4,'Kem ly tiramisu thơm cà phê, lớp kem béo mịn.','2026-11-24 10:07:00'),
(21,80,5,'Combo kem dâu tây xinh xắn, dâu tươi, trẻ con rất thích.','2026-11-27 16:52:00'),
(22,62,5,'Matcha phô mai mặn mặn béo béo lạ miệng, ăn cuốn lắm.','2026-11-21 19:15:00'),
(23,52,4,'Socola sữa hạnh nhân thơm, hạnh nhân giòn bùi.','2026-11-25 09:33:00'),
(24,16,5,'Ốc quế cốm màu giòn vui mắt, kem ngọt vừa.','2026-11-26 14:48:00');

-- Yeu thich mau cho khach hang id=2
INSERT INTO wishlists (id_user, id_product) VALUES (2,65),(2,57),(2,73),(2,49);

-- Lien he mau tu trang Lien he
INSERT INTO contacts (id_user, id_order, type, name, email, phone, message, status, reply, replied_at, created_at) VALUES
(NULL,NULL,'KHAC','Trần Văn Bình','binh.tran@gmail.com','0912345678','Shop có giao kem tới KCN Phú Bài không? Mình muốn đặt số lượng lớn cho công ty.','DA_XONG','Shop có giao tới KCN Phú Bài ạ, đơn số lượng lớn anh liên hệ hotline 0901 000 001 để được báo giá ưu đãi nhé!','2026-11-25 15:00:00','2026-11-25 10:20:00'),
(NULL,NULL,'KHAC','Lê Thị Cúc','cuc.le@gmail.com','0987654321','Kem sầu riêng Musang King còn hàng không shop? Cuối tuần mình ghé mua.','MOI',NULL,NULL,'2026-11-28 15:45:00'),
(3,NULL,'GOP_Y','Nguyễn Văn An','khach3@gmail.com','0910000411','Kem ngon, giao nhanh. Shop nên thêm vị kem khoai môn phô mai nữa nhé!','MOI',NULL,NULL,'2026-12-05 09:30:00');

-- Danh gia dich vu mau (don da hoan thanh)
INSERT INTO service_reviews (id_user, id_order, rating, comment, created_at)
SELECT id_user, id, 5, 'Giao nhanh, kem còn lạnh nguyên, đóng gói cẩn thận!', created_at FROM orders WHERE status='COMPLETED' ORDER BY id LIMIT 3;

-- Diem tich luy mau cho mot so khach hang
UPDATE users SET points = 120 WHERE id = 3;
UPDATE users SET points = 85 WHERE id = 4;
UPDATE users SET points = 40 WHERE id = 5;
INSERT INTO point_transactions (id_user, id_order, points, type, note, created_at) VALUES
(3, NULL, 150, 'EARN', 'Tích điểm từ các đơn hàng đã hoàn thành', '2026-12-01 10:00:00'),
(3, NULL, -30, 'USE', 'Dùng điểm trừ tiền đơn hàng', '2026-12-05 15:30:00'),
(4, NULL, 85, 'EARN', 'Tích điểm từ các đơn hàng đã hoàn thành', '2026-12-03 09:15:00'),
(5, NULL, 40, 'EARN', 'Tích điểm từ các đơn hàng đã hoàn thành', '2026-12-06 20:45:00');

-- Thong bao mau
INSERT INTO notifications (id_user, title, message, link, is_read, created_at) VALUES
(1, 'Chào mừng đến Kem Lạnh Shop', 'Hệ thống thông báo đã sẵn sàng: đơn mới và góp ý mới sẽ hiện tại đây.', 'admin/contacts', 0, NOW()),
(3, 'Bạn có 120 điểm tích lũy', 'Dùng điểm để trừ tiền ở lần thanh toán tiếp theo, 1 điểm = 1.000đ.', 'profile', 0, NOW());

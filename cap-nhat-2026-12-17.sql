-- ============================================================
-- Cap nhat database Kem Lanh Shop ngay 17/12/2026
-- (diem tich luy thanh vien + thong bao trong web)
-- Chay tren database dang co (XAMPP local hoac TiDB Cloud),
-- khong mat du lieu cu. Import lai database.sql thi khong can file nay.
-- ============================================================
USE kem_lanh_shopping;

ALTER TABLE users ADD COLUMN IF NOT EXISTS points INT NOT NULL DEFAULT 0;
ALTER TABLE orders ADD COLUMN IF NOT EXISTS points_used INT NOT NULL DEFAULT 0;
ALTER TABLE orders ADD COLUMN IF NOT EXISTS points_earned INT NOT NULL DEFAULT 0;

CREATE TABLE IF NOT EXISTS point_transactions (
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

CREATE TABLE IF NOT EXISTS notifications (
  id INT PRIMARY KEY AUTO_INCREMENT,
  id_user INT NOT NULL,
  title VARCHAR(150) NOT NULL,
  message VARCHAR(500),
  link VARCHAR(255),
  is_read TINYINT(1) NOT NULL DEFAULT 0,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_notifications_user FOREIGN KEY (id_user) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Diem mau cho khach demo (chi cong khi chua co diem)
UPDATE users SET points = 120 WHERE id = 3 AND points = 0;
UPDATE users SET points = 85 WHERE id = 4 AND points = 0;
UPDATE users SET points = 40 WHERE id = 5 AND points = 0;

-- 3 ma khuyen mai moi (khong trung thi moi them)
INSERT IGNORE INTO coupons (code, percent, min_subtotal, max_discount, expiry_date, status, usage_limit, used_count) VALUES
('KEMMOI15', 15, 150000, 60000, '2027-12-31', 1, 100, 0),
('CUOITUAN20', 20, 250000, 100000, '2027-06-30', 1, 100, 0),
('SINHNHAT25', 25, 400000, 150000, '2027-12-31', 1, 50, 0);

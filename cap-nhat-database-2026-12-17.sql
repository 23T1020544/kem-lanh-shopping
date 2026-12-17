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

-- ============================================================
-- Cap nhat database Kem Lanh Shop ngay 11/12/2026 (3 goi: CSKH + Giao dien + Ky thuat)
-- Chay file nay tren database dang co (XAMPP local hoac TiDB Cloud)
-- de KHONG mat du lieu cu. Neu import lai database.sql tu dau thi khong can file nay.
-- ============================================================
USE kem_lanh_shopping;

-- 1) Bang contacts: phan loai gop y, gan don hang, trang thai xu ly, phan hoi cua shop
ALTER TABLE contacts ADD COLUMN IF NOT EXISTS id_user INT NULL;
ALTER TABLE contacts ADD COLUMN IF NOT EXISTS id_order INT NULL;
ALTER TABLE contacts ADD COLUMN IF NOT EXISTS type VARCHAR(20) NOT NULL DEFAULT 'KHAC';
ALTER TABLE contacts ADD COLUMN IF NOT EXISTS status VARCHAR(20) NOT NULL DEFAULT 'MOI';
ALTER TABLE contacts ADD COLUMN IF NOT EXISTS reply TEXT NULL;
ALTER TABLE contacts ADD COLUMN IF NOT EXISTS replied_at TIMESTAMP NULL;

-- 2) Bang coupons: gioi han luot dung ma giam gia (0 = khong gioi han)
ALTER TABLE coupons ADD COLUMN IF NOT EXISTS usage_limit INT NOT NULL DEFAULT 0;
ALTER TABLE coupons ADD COLUMN IF NOT EXISTS used_count INT NOT NULL DEFAULT 0;
UPDATE coupons SET usage_limit = 200, used_count = 35 WHERE code = 'KEM10' AND usage_limit = 0;
UPDATE coupons SET usage_limit = 50,  used_count = 12 WHERE code = 'KEM20' AND usage_limit = 0;
UPDATE coupons SET usage_limit = 100, used_count = 20 WHERE code = 'KEMNGON' AND usage_limit = 0;

-- 3) Bang danh gia chat luong giao hang / dich vu
CREATE TABLE IF NOT EXISTS service_reviews (
  id INT PRIMARY KEY AUTO_INCREMENT,
  id_user INT NOT NULL,
  id_order INT NOT NULL UNIQUE,
  rating INT NOT NULL,
  comment TEXT,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_service_reviews_user FOREIGN KEY (id_user) REFERENCES users(id),
  CONSTRAINT fk_service_reviews_order FOREIGN KEY (id_order) REFERENCES orders(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Nang cap DB CU len ban moi (giu nguyen du lieu). Chay 1 lan trong phpMyAdmin (tab SQL) tren DB cat_defender.
-- Neu cai moi tu dau, chi can chay schema.sql (da gom san), KHONG can file nay.
USE cat_defender;

ALTER TABLE users               ADD COLUMN diamonds INT NOT NULL DEFAULT 0 AFTER coins;
ALTER TABLE categories          ADD COLUMN diamond_only TINYINT(1) NOT NULL DEFAULT 0;
ALTER TABLE orders              ADD COLUMN currency VARCHAR(10) NOT NULL DEFAULT 'COIN' AFTER total;
ALTER TABLE wallet_transactions ADD COLUMN currency VARCHAR(10) NOT NULL DEFAULT 'COIN' AFTER amount;

-- Danh muc "Mèo Huyền Thoại" chi mua bang kim cuong; doi gia sang kim cuong
UPDATE categories SET diamond_only = 1, description = 'Siêu hiếm, chỉ mua được bằng kim cương.' WHERE name = 'Mèo Huyền Thoại';
UPDATE products SET price = 80  WHERE name = 'Hoàng Kim';
UPDATE products SET price = 120 WHERE name = 'Ngân Hà';
UPDATE products SET price = 160 WHERE name = 'Bóng Đêm';
UPDATE products SET price = 220 WHERE name = 'Thiên Lôi';
UPDATE products SET price = 300 WHERE name = 'Chúa Tể';

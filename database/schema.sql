-- Cat Defender Shop - MySQL / MariaDB (XAMPP)
-- Chay trong phpMyAdmin (tab SQL) hoac: mysql -u root < schema.sql
CREATE DATABASE IF NOT EXISTS cat_defender CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE cat_defender;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS scores, wallet_transactions, user_products, order_items, orders, products, categories, users;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE users (
  id            INT AUTO_INCREMENT PRIMARY KEY,
  username      VARCHAR(40)  NOT NULL UNIQUE,
  password_hash VARCHAR(200) NOT NULL,
  full_name     VARCHAR(100) NOT NULL,
  role          ENUM('USER','ADMIN') NOT NULL DEFAULT 'USER',
  coins         INT NOT NULL DEFAULT 0 CHECK (coins >= 0),
  diamonds      INT NOT NULL DEFAULT 0 CHECK (diamonds >= 0),
  created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE categories (
  id          INT AUTO_INCREMENT PRIMARY KEY,
  name        VARCHAR(80) NOT NULL UNIQUE,
  description VARCHAR(255) DEFAULT '',
  sort_order  INT NOT NULL DEFAULT 0,
  diamond_only TINYINT(1) NOT NULL DEFAULT 0   -- 1: meo trong danh muc nay CHI mua bang kim cuong (gia = so kim cuong)
) ENGINE=InnoDB;

CREATE TABLE products (
  id           INT AUTO_INCREMENT PRIMARY KEY,
  category_id  INT NOT NULL,
  name         VARCHAR(80) NOT NULL,
  description  VARCHAR(500) DEFAULT '',
  price        INT NOT NULL CHECK (price >= 0),   -- xu, hoac kim cuong neu danh muc diamond_only
  sprite_id    INT NOT NULL,              -- 1..15 -> assets/sprites/cat{n}_*.png
  damage       INT NOT NULL DEFAULT 10,   -- sat thuong moi vien dan
  fire_rate_ms INT NOT NULL DEFAULT 600,  -- thoi gian giua 2 lan ban (ms)
  active       TINYINT(1) NOT NULL DEFAULT 1,
  CONSTRAINT fk_product_category FOREIGN KEY (category_id) REFERENCES categories(id)
) ENGINE=InnoDB;

CREATE TABLE orders (
  id             INT AUTO_INCREMENT PRIMARY KEY,
  user_id        INT NOT NULL,
  total          INT NOT NULL,
  currency       VARCHAR(10) NOT NULL DEFAULT 'COIN',   -- COIN | DIAMOND
  payment_method VARCHAR(20) NOT NULL DEFAULT 'WALLET',
  status         VARCHAR(20) NOT NULL DEFAULT 'PAID',
  created_at     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_order_user FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB;

CREATE TABLE order_items (
  id         INT AUTO_INCREMENT PRIMARY KEY,
  order_id   INT NOT NULL,
  product_id INT NOT NULL,
  price      INT NOT NULL,                -- gia tai thoi diem mua
  CONSTRAINT fk_item_order   FOREIGN KEY (order_id)   REFERENCES orders(id) ON DELETE CASCADE,
  CONSTRAINT fk_item_product FOREIGN KEY (product_id) REFERENCES products(id)
) ENGINE=InnoDB;

-- Kho do: moi con meo chi so huu 1 lan
CREATE TABLE user_products (
  user_id     INT NOT NULL,
  product_id  INT NOT NULL,
  acquired_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (user_id, product_id),
  CONSTRAINT fk_up_user    FOREIGN KEY (user_id)    REFERENCES users(id) ON DELETE CASCADE,
  CONSTRAINT fk_up_product FOREIGN KEY (product_id) REFERENCES products(id)
) ENGINE=InnoDB;

-- Lich su vi: TOPUP (nap kim cuong / qua tang), PURCHASE (mua), REWARD (thuong khi choi game)
CREATE TABLE wallet_transactions (
  id         INT AUTO_INCREMENT PRIMARY KEY,
  user_id    INT NOT NULL,
  amount     INT NOT NULL,
  currency   VARCHAR(10) NOT NULL DEFAULT 'COIN',   -- COIN | DIAMOND
  type       VARCHAR(20) NOT NULL,
  note       VARCHAR(200) DEFAULT '',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_wt_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE scores (
  id         INT AUTO_INCREMENT PRIMARY KEY,
  user_id    INT NOT NULL,
  wave       INT NOT NULL,
  kills      INT NOT NULL,
  win        TINYINT(1) NOT NULL DEFAULT 0,
  coins      INT NOT NULL DEFAULT 0,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_score_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ===== DU LIEU MAU =====
-- admin / admin123   |   demo / 123456   (mat khau bam PBKDF2-HMAC-SHA256)
INSERT INTO users (username, password_hash, full_name, role, coins, diamonds) VALUES
 ('admin', '65536:0eb115a3d979a2826307a2a481518a9a:5ab4d92dc73d00b896bbe0d3e2b7448d3a9f53310b16d56c04f6e2a93bae2a98', 'Quản trị viên', 'ADMIN', 9999, 0),
 ('demo',  '65536:b97edc2af4542927db7cf5e8384a3f4e:f672e2bc8a3ada8393acc467a8dd4984c3c2cef0871cfcadf4f55e9209d87758', 'Người chơi Demo', 'USER', 800, 0);

INSERT INTO categories (name, description, sort_order, diamond_only) VALUES
 ('Mèo Tân Binh',     'Những chiến binh đầu tiên bảo vệ bức tường.', 1, 0),
 ('Mèo Chiến Binh',   'Hỏa lực mạnh hơn, bắn nhanh hơn.', 2, 0),
 ('Mèo Huyền Thoại',  'Siêu hiếm, chỉ mua được bằng kim cương.', 3, 1);

INSERT INTO products (category_id, name, description, price, sprite_id, damage, fire_rate_ms) VALUES
 (1, 'Mướp',      'Mèo khởi đầu, miễn phí cho mọi người chơi.', 0,    1, 14, 600),
 (1, 'Tắc',       'Nhanh nhẹn, bắn đều tay.',                  150,  2, 16, 580),
 (1, 'Bông',      'Mèo mũ trùm, ngắm bắn chuẩn.',             200,  3, 18, 560),
 (1, 'Mít',       'Cầm súng dài, sát thương ổn định.',        250,  4, 20, 540),
 (1, 'Cải',       'Tân binh xuất sắc nhất lứa.',              300,  5, 22, 520),
 (2, 'Sấm',       'Tiếng súng nổ vang cả con phố.',           400,  6, 26, 500),
 (2, 'Chớp',      'Bắn nhanh như chớp.',                      500,  7, 28, 470),
 (2, 'Bão',       'Càn quét mọi làn đường.',                  600,  8, 30, 450),
 (2, 'Lửa',       'Đạn nóng bỏng, quái nào cũng sợ.',         700,  9, 33, 430),
 (2, 'Đá',        'Lì đòn, sát thương nặng.',                 800, 10, 36, 420),
 (3, 'Hoàng Kim', 'Huyền thoại ánh vàng.', 80, 11, 42, 400),
 (3, 'Ngân Hà',   'Bắn xa, bắn chuẩn, bắn liên tục.', 120, 12, 46, 380),
 (3, 'Bóng Đêm',  'Sát thủ trong bóng tối.', 160, 13, 50, 360),
 (3, 'Thiên Lôi', 'Sấm sét giáng xuống đầu zombie.', 220, 14, 55, 340),
 (3, 'Chúa Tể',   'Vua của mọi loài mèo.', 300, 15, 62, 320);

-- Mèo khởi đầu cho admin và người chơi mẫu
INSERT INTO user_products (user_id, product_id) VALUES (1, 1), (2, 1);
INSERT INTO wallet_transactions (user_id, amount, currency, type, note) VALUES (2, 800, 'COIN', 'TOPUP', 'Quà tặng khởi đầu');

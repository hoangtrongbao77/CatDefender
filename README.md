# Cat Defender Shop (Servlet/JSP + Tomcat 10 + XAMPP MySQL)

Web shop bán mèo chiến binh + game canvas "mèo thủ thành đánh zombie".
Mèo thường mua bằng **xu** (kiếm khi chơi game), **mèo huyền thoại chỉ mua bằng kim cương** (nạp ở trang *Nạp game*, thanh toán giả lập). Mua trực tiếp trong cửa hàng, mang mèo ra chơi để kiếm thêm xu.

## Yêu cầu
- JDK 17+, Maven 3.8+
- XAMPP (chỉ cần bật **MySQL**), phpMyAdmin
- Tomcat 10.x (10.0 hoặc 10.1, namespace `jakarta.*`)

## Cài đặt
1. XAMPP Control Panel → Start **MySQL**.
2. phpMyAdmin → tab **SQL** → dán toàn bộ `database/schema.sql` → Go (tự tạo DB `cat_defender` + dữ liệu mẫu).
3. Nếu MySQL của bạn có mật khẩu root, sửa `src/main/resources/db.properties`.
4. Build: `mvn clean package` → file `target/CatDefender.war`.
5. Chép WAR vào `<TOMCAT>/webapps/` rồi chạy Tomcat (hoặc deploy bằng IntelliJ/Eclipse/NetBeans, context path `/CatDefender`).
6. Mở http://localhost:8080/CatDefender/

Tài khoản mẫu: `demo / 123456` (800 xu), `admin / admin123` (quản trị). Tài khoản đăng ký mới nhận **150 xu** + mèo khởi đầu.

**Đã có DB cũ?** chạy `database/migrate_v2.sql` (thêm cột kim cương, đổi giá mèo huyền thoại) thay vì `schema.sql` để không mất dữ liệu.

## Chức năng
| Nhóm | Mô tả |
|---|---|
| Category | Danh mục mèo (Tân Binh / Chiến Binh / Huyền Thoại); admin thêm/sửa/xóa, tick "Chỉ bán bằng kim cương" cho danh mục huyền thoại |
| Cửa hàng | Danh sách, lọc theo danh mục, tìm kiếm, chi tiết; **mua trực tiếp** (không còn giỏ hàng), mỗi mèo mua 1 lần |
| Thanh toán | Một transaction: kiểm tra giá/loại tiền thật từ DB, trừ xu (mèo thường) hoặc kim cương (mèo huyền thoại), không đủ thì rollback |
| Nạp game | `/topup`: các gói kim cương 50 / 120 / 300 / 800 (+ quà tặng), thanh toán giả lập |
| Ví | `/wallet`: số dư xu + kim cương, lịch sử giao dịch |
| Kho mèo | Xem mèo đã sở hữu |
| Game | Chọn tối đa 5 mèo, 5 đợt, boss ở đợt 3 và 5; server tính thưởng xu (tối đa 400 xu/lượt) |
| Admin | **Nhân vật** (thêm/sửa/ẩn), **Danh mục**, **Người dùng** (xem danh sách + số dư), **Đơn hàng** (chỉ admin thấy) |
| Bảo mật | PBKDF2 mật khẩu, CSRF token, PreparedStatement, Filter phân quyền Admin, chống open-redirect |

## Cấu trúc
```
src/main/java/com/catdefender
  model/            User, Category, Product, Order, OrderItem, Cart ...
  dao/              Interface: UserDao, CategoryDao, ProductDao, OrderDao ...
  dao/impl/         Impl:      UserDaoImpl, CategoryDaoImpl, ProductDaoImpl, OrderDaoImpl (thanh toán) ...
  controller/       Servlet người dùng + GameApiServlet (JSON cho game)
  controller/admin/ Servlet quản trị
  filter/           Encoding, CSRF, Auth, Admin
  util/             DBUtil, PasswordUtil, Web
src/main/webapp
  WEB-INF/views/    JSP (đặt trong WEB-INF nên chỉ truy cập qua Servlet)
  assets/           css, js/game.js, sprites (đã gộp sprite sheet), ui
database/schema.sql
```

## Asset & bản quyền
Sprite/UI lấy từ gói Craftpix bạn cung cấp, đã gộp thành sprite sheet bằng script. Hãy đọc giấy phép tại
https://craftpix.net/file-licenses/ trước khi công bố. Font tiêu đề **Passion One** (Google Fonts, tải qua CDN nên cần Internet;
muốn chạy offline thì tải TTF về `assets/fonts/` và thêm `@font-face`).

# ☕ Hệ Thống Quản Lý Quán Cà Phê (Cafe Management System)

![Java](https://img.shields.io/badge/Java-17%2B-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![GUI](https://img.shields.io/badge/GUI-Java%20Swing%20%2B%20FlatLaf%203.4.1-4A2C11?style=flat-square)
![Theme](https://img.shields.io/badge/Theme-Light%20%26%20Dark%20Mode-321C09?style=flat-square)
![MySQL](https://img.shields.io/badge/Database-MySQL%20%2F%20MariaDB-4479A1?style=flat-square&logo=mysql&logoColor=white)
![Maven](https://img.shields.io/badge/Build-Apache%20Maven-C71A36?style=flat-square&logo=apachemaven&logoColor=white)

Ứng dụng desktop quản lý quán cà phê viết bằng **Java Swing (JDK 17+)**, xây dựng theo kiến trúc **MVC + DAO**, sử dụng **FlatLaf 3.4.1** hỗ trợ **Chế độ Sáng / Tối**, kết nối **MySQL / MariaDB (JDBC)** an toàn đa luồng và tích hợp đầy đủ nghiệp vụ bán hàng POS, quản lý thực đơn hai chế độ (Dạng Bảng & Dạng Thẻ), biểu đồ doanh thu Java 2D, xuất báo cáo Excel (CSV) và quản trị phân quyền.

---

## 🌟 Điểm nổi bật về Giao diện & Kỹ thuật

- **Giao diện hiện đại & Chế độ Sáng / Tối (`FlatLightLaf` / `FlatDarkLaf`):** Toàn bộ nút bấm, ô nhập liệu, bảng và thanh cuộn được bo tròn đồng bộ (`UIStyleUtil`); chuyển đổi trực tiếp giữa **Chế độ Sáng** và **Chế độ Tối** theo thời gian thực ngay trên Sidebar.
- **Đồng hồ thời gian thực chạy ngầm (`Thread`):** Luồng nền daemon `RealtimeClock-Thread` cập nhật liên tục `HH:mm:ss - dd/MM/yyyy` ngay dưới logo `CAFE MANAGEMENT` trên mọi màn hình và tự động dừng sạch khi đăng xuất hoặc đóng cửa sổ.
- **Thực đơn hai chế độ hiển thị (`Dạng Bảng` ↔ `Dạng Thẻ Grid`):** Nút chuyển đổi nổi bật ngay trên thanh công cụ màn hình **Menu** (dùng được cho cả `ADMIN` và `USER`), hiển thị lưới 3 cột gồm ảnh món, phân loại, tên món, giá bán và đồng bộ trực tiếp với khung xem trước cùng thao tác Sửa/Xóa.
- **Biểu đồ cột doanh thu (`Graphics2D`):** Vẽ trực tiếp bằng Java 2D với cột gradient màu cà phê, lưới ngang nét đứt, tự động cập nhật theo kỳ thống kê và tương thích hoàn toàn với chế độ Sáng/Tối.
- **Thẻ trạng thái màu (Status Badge Pill) & Zebra Table:** Toàn bộ bảng `JTable` có dòng xen kẽ nhẹ, bỏ đường kẻ dọc, căn phải cột tiền tệ, kèm thẻ pill màu ngữ nghĩa (`Completed`, `Processing`, `Pending`, `Cancelled`).
- **An toàn đa luồng & Giao dịch CSDL (Transaction):** `DBConnection` cấp kết nối độc lập theo từng truy vấn (tránh xung đột giữa `SwingWorker` và EDT); lưu đơn hàng sử dụng **Transaction + Rollback** và ràng buộc `ON DELETE RESTRICT` bảo toàn dữ liệu hóa đơn lịch sử.

---

## ✨ Tính năng chi tiết theo phân hệ

| Phân hệ | Mô tả chức năng |
| :--- | :--- |
| **🔐 Đăng nhập, Phân quyền & Đổi mật khẩu** | Xác thực qua Email/Mật khẩu (`UserDAO.authenticate`) phân biệt rõ **lỗi kết nối MySQL** với **sai tài khoản**; phân quyền **`ADMIN`** và **`USER`**; hỗ trợ **Đổi mật khẩu cá nhân** trực tiếp từ Sidebar; đồng bộ biểu tượng ứng dụng `cafe_logo.png` trên cửa sổ & Taskbar. |
| **📊 Dashboard, Biểu đồ & Xuất CSV** | 4 thẻ chỉ số nổi khối có hiệu ứng hover; lọc thống kê theo kỳ (**Tất cả / Hôm nay / 7 ngày gần đây / Tháng này / Năm nay**); **biểu đồ cột doanh thu theo ngày**; tải dữ liệu bất đồng bộ (`SwingWorker`) và **xuất báo cáo CSV (UTF-8 BOM)** mở chuẩn tiếng Việt trong Excel. |
| **🍵 Thực đơn (Menu) & Quản lý Danh mục** | Nút chuyển đổi nhanh **Dạng Thẻ / Dạng Bảng** trên thanh công cụ; thêm, sửa, xóa món và **Quản lý Danh mục (CRUD)** (Admin); lọc theo danh mục, tìm nhanh bằng phím `Enter`, xem trước và chọn ảnh từ `images/`; chặn xóa món đã phát sinh trong hóa đơn cũ. |
| **👥 Quản lý Khách hàng** | Thêm, sửa, xóa, tìm kiếm khách hàng theo tên, SĐT, Email; theo dõi số đơn tích lũy (`orders_count`); kiểm tra định dạng Email (`@`) và SĐT đúng 10 chữ số. |
| **🧾 Đơn hàng (POS), Lọc đơn & In hóa đơn** | Giỏ hàng POS tự động **cộng dồn món trùng**, nút **Xóa món**, lưu đơn theo **Transaction + Rollback**; lọc đơn theo trạng thái, mã đơn/tên khách hàng/thu ngân và **khoảng ngày (Từ ngày – Đến ngày)**; cập nhật trạng thái và xem/in hóa đơn có đầy đủ ngày giờ. |
| **🛡️ Quản lý Tài khoản (Admin)** | Quản trị danh sách tài khoản, thêm/sửa/xóa và phân quyền `ADMIN` / `USER`; bảo vệ chống xóa tài khoản quản trị gốc (`id = 1`) và tài khoản đang đăng nhập. |

---

## 🛠️ Công nghệ sử dụng

- **Ngôn ngữ:** Java 17+ (`--release 17`, múi giờ `Asia/Ho_Chi_Minh`)
- **Giao diện (GUI):** Java Swing + [FlatLaf 3.4.1](https://www.formdev.com/flatlaf/) (`FlatLightLaf` & `FlatDarkLaf`) + Java 2D (`Graphics2D`)
- **Cơ sở dữ liệu:** MySQL 5.7+ / 8.0+ hoặc MariaDB 10.4+ (XAMPP / phpMyAdmin / MySQL Workbench)
- **Kết nối CSDL:** MySQL Connector/J `8.3.0` (JDBC)
- **Build & Quản lý thư viện:** Apache Maven (tương thích Apache NetBeans, VS Code / Antigravity IDE, IntelliJ IDEA)

---

## 📁 Cấu trúc thư mục

```text
QuanLyCafe/
├── .gitignore                                      # Loại trừ thư mục build (target/, *.class, IDE files)
├── BaoCaoKLTN.docx                                 # Báo cáo đồ án/khóa luận (Mục lục tự động, UML/ERD, thuật toán & ảnh giao diện)
├── BÁO CÁO HỆ THỐNG QUẢN LÝ QUÁN CAFE.pptx         # Slide thuyết trình báo cáo (18 slide)
├── README.md                                       # Tài liệu hướng dẫn chính
└── CafeManagementSystem/
    ├── pom.xml                                     # Cấu hình Maven, dependencies & đóng gói thư mục images/
    ├── nbactions.xml                               # Cấu hình Run cho Apache NetBeans
    ├── README.md                                   # Hướng dẫn chạy nhanh
    ├── database/
    │   └── cafe_db.sql                             # Script tạo CSDL, 6 bảng, ràng buộc khóa ngoại & dữ liệu mẫu
    ├── images/                                     # Toàn bộ 27 icon giao diện và hình ảnh món ăn (nguồn ảnh duy nhất)
    └── src/main/java/com/cafemanagement/           # 24 tệp mã nguồn Java theo mô hình MVC + DAO
        ├── dao/                                    # 5 lớp: CategoryDAO, CustomerDAO, OrderDAO, ProductDAO, UserDAO
        ├── model/                                  # 6 lớp: Category, Customer, Order, OrderDetail, Product, User
        ├── util/                                   # 5 lớp: DBConnection, FormatUtil, ImageUtil, UIStyleUtil, ValidationUtil
        └── view/                                   # 8 lớp: MainApp, LoginForm, DashboardForm, DashboardPanel, MenuPanel, CustomersPanel, OrdersPanel, UsersPanel
```

---

## 🗄️ Thiết kế Cơ sở dữ liệu (`cafe_db`)

Script [`CafeManagementSystem/database/cafe_db.sql`](CafeManagementSystem/database/cafe_db.sql) khởi tạo cơ sở dữ liệu `cafe_db` (`utf8mb4_unicode_ci`) gồm **6 bảng** với đầy đủ khóa chính, khóa ngoại và dữ liệu mẫu:

1. `users` — Tài khoản quản trị viên và nhân viên (`role`: `ADMIN` / `USER`, `email` duy nhất).
2. `categories` — Danh mục đồ uống và bánh ngọt (`name` duy nhất).
3. `products` — Danh sách món ăn/đồ uống (`id` liên tiếp `1..10`), đơn giá và đường dẫn ảnh (`image_path`).
4. `customers` — Hồ sơ khách hàng và số đơn hàng tích lũy (`orders_count` đồng bộ với bảng `orders`).
5. `orders` — Thông tin đơn hàng, tổng tiền, trạng thái (`Pending`, `Processing`, `Completed`, `Cancelled`) và thời gian đặt.
6. `order_details` — Chi tiết từng món trong hóa đơn; khóa ngoại `fk_od_prod` đặt **`ON DELETE RESTRICT`** giúp bảo vệ dữ liệu hóa đơn lịch sử không bị mất khi có thao tác xóa sản phẩm.

---

## 🚀 Hướng dẫn cài đặt và chạy dự án

### 1. Yêu cầu môi trường

- **JDK 17** trở lên (`java -version`).
- **MySQL Server** hoặc **XAMPP** (khởi động MySQL ở cổng mặc định `3306`).
- **Apache NetBeans** (khuyến nghị), **VS Code / Antigravity IDE** (cài Extension Pack for Java), hoặc **Apache Maven**.

### 2. Tải mã nguồn

```bash
git clone https://github.com/T1sc0tt/QuanLyCafe.git
cd QuanLyCafe
```

### 3. Khởi tạo cơ sở dữ liệu MySQL

1. Khởi động **MySQL** (qua **XAMPP Control Panel** hoặc Windows Services).
2. Import file [`CafeManagementSystem/database/cafe_db.sql`](CafeManagementSystem/database/cafe_db.sql) bằng **1 trong 3 cách**:
   - **phpMyAdmin (XAMPP):** Mở `http://localhost/phpmyadmin` → tab **Import** → chọn `cafe_db.sql` → bấm **Import / Go**.
   - **MySQL Workbench:** **File → Open SQL Script...** → chọn `cafe_db.sql` → bấm **Execute**.
   - **Dòng lệnh:**
     ```bash
     mysql -u root -p < CafeManagementSystem/database/cafe_db.sql
     ```

### 4. Kiểm tra cấu hình kết nối MySQL

Mở [`DBConnection.java`](CafeManagementSystem/src/main/java/com/cafemanagement/util/DBConnection.java) và đối chiếu thông số với máy của bạn:

```java
private static final String HOST = "localhost";
private static final String PORT = "3306";
private static final String DB_NAME = "cafe_db";
private static final String USER = "root";
private static final String PASS = ""; // Mặc định XAMPP để trống; điền mật khẩu nếu dùng MySQL Server riêng
```

### 5. Chạy chương trình

#### Cách 1: Apache NetBeans (Khuyến nghị)
1. Mở **Apache NetBeans** → **File → Open Project...** → chọn đúng thư mục `CafeManagementSystem`.
2. Chuột phải vào dự án → **Clean and Build** để Maven tải `mysql-connector-j`, `flatlaf` và đóng gói thư mục `images/`.
3. Bấm **Run (`F6`)** để khởi chạy `com.cafemanagement.view.MainApp`.

#### Cách 2: VS Code / Antigravity IDE
1. Chọn **File → Open Folder...** và mở đúng thư mục `CafeManagementSystem` (thư mục chứa `pom.xml`) để Java Language Server tự nhận Maven classpath.
2. Mở [`MainApp.java`](CafeManagementSystem/src/main/java/com/cafemanagement/view/MainApp.java) và bấm **Run (▶)**.

#### Cách 3: Maven CLI
```bash
cd CafeManagementSystem
mvn clean compile exec:java
```

---

## 🔑 Tài khoản đăng nhập mẫu

| Vai trò | Email đăng nhập | Mật khẩu | Quyền hạn |
| :--- | :--- | :--- | :--- |
| **ADMIN** | `admin@gmail.com` | `admin123` | Toàn quyền (điền sẵn ở màn hình đăng nhập) |
| **ADMIN** | `duyanh@gmail.com` | `12345` | Toàn quyền quản trị |
| **USER** | `truonganh@gmail.com` | `1234` | Nhân viên bán hàng (ẩn mục Quản lý tài khoản & nút Thêm/Sửa/Xóa Menu/Danh mục) |

---

## ✅ Kết quả kiểm thử hệ thống

Toàn bộ hệ thống đã được kiểm thử tổng thể không phá hủy dữ liệu:

- **Biên dịch (`javac --release 17 -Xlint:deprecation -Xlint:unchecked`):** `24/24` tệp Java biên dịch thành công, **0 lỗi, 0 cảnh báo**.
- **Cơ sở dữ liệu & Ràng buộc:** Đủ `6/6` bảng, khóa ngoại `fk_od_prod` đặt `ON DELETE RESTRICT`, ID sản phẩm liên tiếp `1..10`, số đơn khách hàng (`orders_count`) đồng bộ chính xác với bảng `orders`.
- **Tầng DAO & Đa luồng:** `40/40` truy vấn song song trên 10 luồng thành công không lỗi; xác thực tài khoản, lọc/tìm kiếm đơn hàng, thống kê doanh thu theo ngày và cơ chế chặn xóa sản phẩm đang có trong hóa đơn đều hoạt động chính xác.
- **Tài nguyên ảnh & Giao diện Swing:** `27/27` tệp ảnh trong `images/` và `10/10` đường dẫn ảnh món ăn đọc hợp lệ qua `ImageIO`; toàn bộ form/panel khởi tạo và hiển thị ổn định trên cả **Light Mode** và **Dark Mode** (bao gồm Menu Dạng Thẻ/Dạng Bảng và biểu đồ doanh thu 2D); luồng nền `RealtimeClock-Thread` chạy và tự giải phóng sạch khi đóng cửa sổ.

---

## 📄 Tài liệu báo cáo đi kèm

- **Báo cáo Word:** [`BaoCaoKLTN.docx`](BaoCaoKLTN.docx) — Tài liệu báo cáo hoàn chỉnh với Mục lục tự động, cơ sở lý thuyết & thuật toán cốt lõi, hệ thống sơ đồ phân tích thiết kế (Kiến trúc, BFD, Use Case, Sequence, Class, ERD), đặc tả 6 bảng CSDL và ảnh chụp giao diện thực tế.
- **Slide thuyết trình:** [`BÁO CÁO HỆ THỐNG QUẢN LÝ QUÁN CAFE.pptx`](B%C3%81O%20C%C3%81O%20H%E1%BB%86%20TH%E1%BB%90NG%20QU%E1%BA%A2N%20L%C3%9D%20QU%C3%81N%20CAFE.pptx) — Bộ 18 slide trình chiếu tinh gọn đã đồng bộ nội dung, 07 thuật toán cốt lõi và hình ảnh mới nhất với báo cáo Word.

---

## 🔧 Khắc phục lỗi thường gặp

- **`Communications link failure`:** Chưa bật MySQL hoặc cổng khác `3306` → kiểm tra XAMPP/MySQL và hằng số `PORT` trong `DBConnection.java`.
- **`Access denied for user 'root'@'localhost'`:** Sai `USER` hoặc `PASS` trong `DBConnection.java`.
- **`Unknown database 'cafe_db'`:** Chưa import file `CafeManagementSystem/database/cafe_db.sql`.
- **`MainApp.java isn't on the classpath` (trong VS Code / Antigravity IDE):** Do đang mở thư mục cha thay vì mở trực tiếp thư mục `CafeManagementSystem` chứa `pom.xml` → dùng **File → Open Folder...** mở đúng `CafeManagementSystem` và chạy lệnh `Java: Clean Java Language Server Workspace` nếu cần.
- **Không thấy ảnh mới thêm vào `images/`:** Chạy **Clean and Build** (hoặc `mvn process-resources`) để Maven đồng bộ thư mục `images/` vào classpath.

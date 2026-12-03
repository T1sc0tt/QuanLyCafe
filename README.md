# ☕ Hệ Thống Quản Lý Quán Cà Phê (Cafe Management System)

![Java](https://img.shields.io/badge/Java-17%2B-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/GUI-Java%20Swing%20%2B%20FlatLaf%203.4.1-4A2C11?style=flat-square)
![MySQL](https://img.shields.io/badge/Database-MySQL%20%2F%20MariaDB-4479A1?style=flat-square&logo=mysql&logoColor=white)
![Maven](https://img.shields.io/badge/Build-Apache%20Maven-C71A36?style=flat-square&logo=apachemaven&logoColor=white)

Ứng dụng desktop quản lý quán cà phê được xây dựng bằng **Java Swing**, giao diện hiện đại với thư viện **FlatLaf**, kết nối cơ sở dữ liệu **MySQL (JDBC)** theo kiến trúc **MVC + DAO** gọn gàng, dễ bảo trì và mở rộng.

---

## ✨ Tính năng chính

| Phân hệ | Mô tả chức năng |
| :--- | :--- |
| **🔐 Đăng nhập & Phân quyền** | Xác thực người dùng qua Email/Mật khẩu; hỗ trợ 2 vai trò **`ADMIN`** (toàn quyền hệ thống) và **`USER`** (nhân viên bán hàng). |
| **📊 Dashboard (Tổng quan)** | Thống kê nhanh tổng doanh thu, tổng số đơn hàng, khách hàng, thực đơn và danh sách đơn hàng gần nhất (tải dữ liệu bất đồng bộ qua `SwingWorker`). |
| **🍵 Quản lý Thực đơn (Menu)** | Thêm, sửa, xóa món ăn/đồ uống; lọc theo danh mục; tìm kiếm theo tên; xem trước hình ảnh món và chọn ảnh từ thư mục `images/`. |
| **👥 Quản lý Khách hàng** | Lưu trữ và tra cứu thông tin khách hàng, theo dõi số đơn đã đặt; tích hợp kiểm tra định dạng Email và SĐT 10 chữ số. |
| **🧾 Quản lý Đơn hàng & In hóa đơn** | Tạo đơn hàng mới theo giỏ hàng nhiều món, tự động tính thành tiền, lọc và cập nhật trạng thái đơn (`Pending`, `Processing`, `Completed`, `Cancelled`), xem chi tiết và in hóa đơn. |
| **🛡️ Quản lý Tài khoản (Admin)** | Quản trị danh sách nhân viên, cấp mới, chỉnh sửa thông tin và phân quyền `ADMIN` / `USER` (chỉ hiển thị với tài khoản Admin). |

---

## 🛠️ Công nghệ sử dụng

- **Ngôn ngữ:** Java 17+
- **Giao diện (UI):** Java Swing + [FlatLaf 3.4.1](https://www.formdev.com/flatlaf/) (`FlatLightLaf`)
- **Cơ sở dữ liệu:** MySQL 5.7+ / 8.0+ hoặc MariaDB (XAMPP / phpMyAdmin / MySQL Workbench)
- **Kết nối CSDL:** MySQL Connector/J `8.3.0` (JDBC)
- **Quản lý thư viện & Build:** Apache Maven (tương thích hoàn toàn với Apache NetBeans)

---

## 📁 Cấu trúc thư mục

```text
QuanLyCafe/
├── BaoCaoKLTN .docx                        # Tài liệu báo cáo dự án
├── README.md                               # Tài liệu hướng dẫn dự án
└── CafeManagementSystem/
    ├── pom.xml                             # Cấu hình Maven, dependencies & đóng gói tài nguyên
    ├── nbactions.xml                       # Cấu hình Run cho Apache NetBeans
    ├── database/
    │   └── cafe_db.sql                     # Script tạo CSDL, 6 bảng & dữ liệu mẫu
    ├── images/                             # Toàn bộ icon giao diện và hình ảnh món ăn
    └── src/main/java/com/cafemanagement/
        ├── dao/                            # Tầng truy vấn CSDL (UserDAO, ProductDAO, OrderDAO, ...)
        ├── model/                          # Các lớp thực thể (User, Product, Category, Customer, Order, OrderDetail)
        ├── util/                           # Tiện ích (DBConnection, ImageUtil, ValidationUtil, FormatUtil)
        └── view/                           # Giao diện Swing (MainApp, LoginForm, DashboardForm & các Panel)
```

---

## 🗄️ Thiết kế Cơ sở dữ liệu (`cafe_db`)

Script [`CafeManagementSystem/database/cafe_db.sql`](CafeManagementSystem/database/cafe_db.sql) khởi tạo cơ sở dữ liệu `cafe_db` (UTF-8 `utf8mb4_unicode_ci`) gồm **6 bảng** có đầy đủ khóa chính, khóa ngoại và dữ liệu mẫu:

1. `users` — Tài khoản quản trị viên và nhân viên (`role`: `ADMIN` / `USER`).
2. `categories` — Danh mục đồ uống và bánh ngọt.
3. `products` — Danh sách món ăn/đồ uống, giá bán và đường dẫn ảnh (`image_path`).
4. `customers` — Hồ sơ khách hàng và số lượng đơn hàng.
5. `orders` — Thông tin đơn hàng, tổng tiền, trạng thái và thời gian đặt.
6. `order_details` — Chi tiết từng món, số lượng, đơn giá và thành tiền trong mỗi đơn hàng.

---

## 🚀 Hướng dẫn cài đặt và chạy dự án

### 1. Yêu cầu môi trường

- **JDK 17** trở lên (kiểm tra bằng `java -version`).
- **MySQL Server** hoặc **XAMPP** (để chạy MySQL và phpMyAdmin).
- **Apache NetBeans** (khuyến nghị) hoặc **Apache Maven** / IDE hỗ trợ Java (VS Code, IntelliJ IDEA).

### 2. Tải mã nguồn

```bash
git clone https://github.com/T1sc0tt/QuanLyCafe.git
cd QuanLyCafe
```

### 3. Khởi tạo cơ sở dữ liệu MySQL

1. Khởi động **MySQL** (qua **XAMPP Control Panel** hoặc dịch vụ MySQL trên máy).
2. Import file [`CafeManagementSystem/database/cafe_db.sql`](CafeManagementSystem/database/cafe_db.sql) bằng **1 trong 3 cách**:
   - **phpMyAdmin (XAMPP):** Truy cập `http://localhost/phpmyadmin` → chọn tab **Import** → chọn file `cafe_db.sql` → bấm **Import / Go**.
   - **MySQL Workbench:** Vào **File → Open SQL Script...** → chọn `cafe_db.sql` → bấm **Execute** (biểu tượng tia sét).
   - **Dòng lệnh:**
     ```bash
     mysql -u root -p < CafeManagementSystem/database/cafe_db.sql
     ```

### 4. Kiểm tra cấu hình kết nối MySQL

Mở file [`DBConnection.java`](CafeManagementSystem/src/main/java/com/cafemanagement/util/DBConnection.java) và đối chiếu với thông số MySQL trên máy của bạn:

```java
private static final String HOST = "localhost";
private static final String PORT = "3306";
private static final String DB_NAME = "cafe_db";
private static final String USER = "root";
private static final String PASS = ""; // Mặc định XAMPP để trống; điền mật khẩu nếu dùng MySQL Server riêng
```

### 5. Chạy chương trình

#### Cách 1: Chạy bằng Apache NetBeans (Khuyến nghị)
1. Mở **Apache NetBeans** → **File → Open Project...** → chọn thư mục `CafeManagementSystem`.
2. Chuột phải vào dự án → chọn **Clean and Build** (để Maven tải `mysql-connector-j`, `flatlaf` và đóng gói thư mục `images/`).
3. Bấm **Run** (`F6`) để khởi chạy lớp chính `com.cafemanagement.view.MainApp`.

#### Cách 2: Chạy bằng Maven CLI
```bash
cd CafeManagementSystem
mvn clean compile exec:java
```

#### Cách 3: Chạy trực tiếp bằng JDK (khi đã có thư viện trong `~/.m2/repository`)
Trên Windows PowerShell (tại thư mục `CafeManagementSystem`):
```powershell
$cp = "target\classes;$env:USERPROFILE\.m2\repository\com\mysql\mysql-connector-j\8.3.0\mysql-connector-j-8.3.0.jar;$env:USERPROFILE\.m2\repository\com\formdev\flatlaf\3.4.1\flatlaf-3.4.1.jar"
java -cp $cp com.cafemanagement.view.MainApp
```

---

## 🔑 Tài khoản đăng nhập mẫu

Dữ liệu mẫu trong `cafe_db.sql` cung cấp sẵn các tài khoản sau để trải nghiệm ngay:

| Vai trò | Email đăng nhập | Mật khẩu | Ghi chú |
| :--- | :--- | :--- | :--- |
| **ADMIN** | `admin@gmail.com` | `admin123` | Toàn quyền (được điền sẵn ở màn hình Login) |
| **ADMIN** | `duyanh@gmail.com` | `12345` | Toàn quyền quản trị |
| **USER** | `truonganh@gmail.com` | `1234` | Nhân viên (ẩn mục quản lý tài khoản Users) |

---

## 🔧 Khắc phục lỗi thường gặp

- **`Communications link failure`:** Chưa khởi động MySQL Server hoặc cổng MySQL khác `3306` → kiểm tra lại XAMPP/MySQL và hằng số `PORT` trong `DBConnection.java`.
- **`Access denied for user 'root'@'localhost'`:** Sai tên đăng nhập hoặc mật khẩu MySQL → cập nhật lại `USER` và `PASS` trong `DBConnection.java`.
- **`Unknown database 'cafe_db'`:** Chưa import file `CafeManagementSystem/database/cafe_db.sql` vào MySQL.
- **Không thấy ảnh mới thêm vào thư mục `images/`:** Chạy **Clean and Build** trong NetBeans (hoặc `mvn process-resources`) để Maven đồng bộ thư mục `images/` vào `target/classes/images/`.

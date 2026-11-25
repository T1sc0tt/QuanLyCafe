# HỆ THỐNG QUẢN LÝ QUÁN CÀ PHÊ (COFFEE SHOP MANAGEMENT SYSTEM)
**Phiên bản: 2.0 (Giao diện chuẩn Nâu - Trắng & Kiểm lỗi nhập liệu nâng cao)**
**Môi trường phát triển tối ưu: Apache NetBeans IDE 29 (hoặc NetBeans 12+) | Java Swing | MySQL 8.x | Maven**

---

## ☕ 1. TỔNG QUAN VỀ PHIÊN BẢN CẬP NHẬT 2.0

Dự án đã được thiết kế lại toàn diện theo các yêu cầu chi tiết:
1. **Thiết kế màu sắc chuẩn xác theo đề tài:**
   - **Panel điều khiển (Sidebar bên trái, Header đăng nhập):** Tông màu nâu cà phê ấm áp (`#4A2C11` / `#321C09`) sang trọng, chữ trắng ngà và điểm nhấn màu vàng hổ phách (`#D4A373`).
   - **Toàn bộ khu vực nội dung còn lại:** Tông màu **TRẮNG** (`#FFFFFF`) tinh khôi, viền xám sáng mềm mại, bảng dữ liệu và thẻ báo cáo trực quan, sắc nét.
2. **Thư mục `images/` chuyên dụng:**
   - Cung cấp sẵn thư mục `images/` ở thư mục gốc dự án và trong `src/main/resources/images/`.
   - Bao gồm các ảnh mẫu món ăn chất lượng cao (`cafe_den.png`, `cafe_sua.png`, `cappuccino.png`, `latte.png`, `tra_dao.png`, `tra_vai.png`, `matcha_latte.png`, `banh_tiramisu.png`, `banh_croissant.png`...).
   - Bao gồm đầy đủ icon các nút bấm điều khiển (`icon_dashboard.png`, `icon_menu.png`, `icon_customers.png`, `icon_orders.png`, `icon_users.png`, `icon_add.png`, `icon_edit.png`, `icon_delete.png`, `icon_print.png`...).
   - Bạn có thể thoải mái thêm, xóa, hoặc đổi ảnh món ăn trực tiếp trong thư mục `images/` này.
3. **Cơ chế kiểm soát & Bẫy lỗi nhập liệu toàn diện (`ValidationUtil.java`):**
   - **Bắt lỗi bỏ trống:** Không cho phép lưu khi chưa điền các trường bắt buộc (`*`).
   - **Bẫy lỗi Số điện thoại:** Bắt buộc số điện thoại phải gồm đúng **10 chữ số** (0-9).
   - **Bẫy lỗi Email:** Bắt buộc email phải chứa ký tự `@` và đúng cấu trúc tên miền hợp lệ.
   - **Bẫy lỗi Giá tiền:** Bắt buộc đơn giá phải là số dương lớn hơn 0 (`price > 0`).
   - **Bẫy lỗi Đơn hàng:** Bắt buộc giỏ hàng phải có ít nhất 1 món và số lượng phải lớn hơn 0 trước khi ghi nhận vào CSDL.

---

## 📂 2. CẤU TRÚC DỰ ÁN TRÊN NETBEANS

```text
CafeManagementSystem/
├── pom.xml                               # File cấu hình Maven (MySQL Connector 8.3 & FlatLaf UI)
├── nbactions.xml                         # Cấu hình phím tắt F6 (Run Project) trong NetBeans
├── images/                               # THƯ MỤC ẢNH MÓN ĂN & BIỂU TƯỢNG (Dễ dàng thay thế)
│   ├── cafe_den.png
│   ├── cafe_sua.png
│   ├── cappuccino.png
│   ├── latte.png
│   ├── tra_dao.png
│   ├── banh_tiramisu.png
│   └── icon_*.png
├── database/
│   └── cafe_db.sql                       # Toàn bộ mã nguồn tạo CSDL MySQL và dữ liệu mẫu
└── src/main/
    ├── resources/images/                 # Bản sao tài nguyên ảnh trong Classpath
    └── java/com/cafemanagement/
        ├── model/                        # Các Entity: User, Customer, Product, Order, OrderDetail...
        ├── dao/                          # Tầng DAO: UserDAO, CustomerDAO, ProductDAO, OrderDAO...
        ├── util/                         # Tiện ích:
        │   ├── DBConnection.java         # Kết nối MySQL qua JDBC
        │   ├── FormatUtil.java           # Định dạng tiền tệ VNĐ và thời gian
        │   ├── ImageUtil.java            # Tiện ích nạp ảnh thông minh & tự phục hồi
        │   └── ValidationUtil.java       # Bộ kiểm tra và bẫy lỗi nhập liệu
        └── view/                         # Giao diện Java Swing:
            ├── MainApp.java              # Lớp khởi chạy hệ thống (Main Entry)
            ├── LoginForm.java            # Màn hình đăng nhập (Panel Header Nâu, Form Trắng)
            ├── DashboardForm.java        # Khung sườn làm việc (Sidebar Nâu, Vùng làm việc Trắng)
            ├── DashboardPanel.java       # Tổng quan 4 thẻ chỉ số & đơn hàng mới
            ├── MenuPanel.java            # Quản lý thực đơn & Xem trước ảnh món ăn
            ├── CustomersPanel.java       # Quản lý khách hàng (Validation SĐT 10 số & Email)
            ├── OrdersPanel.java          # Bán hàng POS, giỏ hàng, tính tiền & in phiếu hóa đơn
            └── UsersPanel.java           # Quản lý tài khoản & phân quyền (Chỉ dành cho Admin)
```

---

## 🚀 3. HƯỚNG DẪN CÀI ĐẶT & CHẠY TRÊN APACHE NETBEANS IDE 29

### Bước 1: Khởi động Cơ sở dữ liệu (MySQL / XAMPP)
1. Mở phần mềm **XAMPP Control Panel**, nhấn **Start** cho 2 dịch vụ **Apache** và **MySQL**.
2. Mở trình duyệt web truy cập địa chỉ: `http://localhost/phpmyadmin/`.
3. Tạo mới một cơ sở dữ liệu có tên chính xác là: `cafe_db`.
4. Chọn cơ sở dữ liệu `cafe_db`, nhấn vào tab **Import** (Nhập).
5. Chọn tệp `database/cafe_db.sql` trong thư mục dự án và bấm nút **Go** (Thực hiện). Hệ thống sẽ tự động tạo đủ 6 bảng kèm dữ liệu thực đơn có liên kết ảnh mẫu.

### Bước 2: Mở dự án trong NetBeans IDE 29
1. Khởi động **Apache NetBeans IDE 29**.
2. Trên thanh menu, chọn: **File** -> **Open Project...** (phím tắt `Ctrl + Shift + O`).
3. Điều hướng tới thư mục giải nén và chọn thư mục **`CafeManagementSystem`** (thư mục có biểu tượng hộp vuông Maven màu vàng).
4. Nhấn nút **Open Project**. NetBeans sẽ tự động nhận diện và đồng bộ các thư viện Maven.

### Bước 3: Chạy ứng dụng
- Nhấn phím **F6** (hoặc nhấn nút tam giác màu xanh lá **Run Project** trên thanh công cụ).
- Cửa sổ đăng nhập sẽ hiển thị.

---

## 🔑 4. TÀI KHOẢN ĐĂNG NHẬP MẶC ĐỊNH

| Loại tài khoản | Email đăng nhập | Mật khẩu | Quyền hạn sử dụng |
| :--- | :--- | :--- | :--- |
| **Quản trị viên (Admin)** | `admin@cafe.com` | `admin123` | Toàn quyền sử dụng tất cả chức năng, quản lý thực đơn, xem doanh thu và phân quyền nhân viên. |
| **Nhân viên (User)** | `staff@cafe.com` | `staff123` | Bán hàng gọi món, tạo đơn, in hóa đơn, quản lý khách hàng (Tự động ẩn tab quản lý tài khoản). |

---

## 🖼️ 5. HƯỚNG DẪN THAY ĐỔI ẢNH MÓN ĂN
- Bạn chỉ cần chép các tệp ảnh `.png` hoặc `.jpg` mới vào thư mục `images/` của dự án.
- Trong giao diện ứng dụng, chọn tab **Quản lý Thực đơn** -> Bấm **Sửa món** hoặc **Thêm món mới** -> Nhấn nút **📁 Chọn...** để chọn tệp ảnh vừa thêm. Ảnh mới sẽ lập tức xuất hiện trên giao diện xem trước!

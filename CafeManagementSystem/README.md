# ☕ Cafe Management System (Java Swing + FlatLaf + MySQL)

Thư mục dự án Maven của **Hệ thống Quản lý Quán Cà Phê** — hỗ trợ giao diện Sáng/Tối (`FlatLaf 3.4.1`), đồng hồ thời gian thực (`Thread`), biểu đồ cột doanh thu (`Graphics2D`), xuất báo cáo CSV (Excel), chuyển đổi thực đơn **Dạng Thẻ (Grid) ↔ Dạng Bảng** ngay trên thanh công cụ, quản lý danh mục CRUD, giỏ hàng POS giao dịch an toàn (Transaction) và phân quyền `ADMIN` / `USER`.

👉 Xem tài liệu mô tả chi tiết, cấu trúc CSDL, kết quả kiểm thử, báo cáo Word/PowerPoint và xử lý lỗi tại **[README.md](../README.md)** ở thư mục gốc.

## Chạy nhanh

1. Khởi động **MySQL** (XAMPP / MySQL Server) và import [`database/cafe_db.sql`](database/cafe_db.sql).
2. Kiểm tra `HOST`, `PORT`, `USER`, `PASS` trong [`DBConnection.java`](src/main/java/com/cafemanagement/util/DBConnection.java).
3. Mở trực tiếp thư mục `CafeManagementSystem` này bằng **Apache NetBeans** (**Clean and Build** → **Run `F6`**), **VS Code / Antigravity IDE** (mở [`MainApp.java`](src/main/java/com/cafemanagement/view/MainApp.java) → bấm **Run**), hoặc chạy bằng Maven CLI:
   ```bash
   mvn clean compile exec:java
   ```
4. Đăng nhập tài khoản mẫu: `admin@gmail.com` / `admin123` (hoặc nhân viên: `truonganh@gmail.com` / `1234`).

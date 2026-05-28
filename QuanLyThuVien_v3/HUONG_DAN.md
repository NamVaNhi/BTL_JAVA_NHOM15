# THƯ VIỆN SỐ v3 — Hướng Dẫn Sử Dụng

## Thay Đổi So Với v2

### 1. Giao Diện Sáng (Light Mode)
- Toàn bộ màu nền chuyển sang palette trắng/xám nhạt (BG_MAIN, BG_WHITE)
- Sidebar giữ nền tối (navy) để tạo tương phản cao, chữ luôn rõ ràng
- Card thống kê Dashboard: nền trắng, viền màu accent trên cùng

### 2. Biểu Tượng Emoji Thay Ô Vuông
- 🏠 Tổng Quan | 📚 Quản Lý Sách | 👥 Quản Lý Độc Giả
- 🔄 Mượn/Trả | 📊 Báo Cáo | ⚠ Quá Hạn | ✔/✘ Trạng thái

### 3. Sửa Chữ Tìm Kiếm Mờ
- Label "Tìm kiếm:" dùng TEXT_PRIMARY (đen) thay TEXT_MUTED (xám nhạt)
- ComboBox: nền trắng, chữ đen rõ

### 4. Sửa Nút Dialog Mờ
- UIManager.put cho Button.background, Button.foreground, Button.font
- Nút dialog (OK, Lỗi, Xác nhận): nền xám nhạt, chữ đen, font đậm
- Panel.background và OptionPane.background đều trắng

## Tạo Dữ Liệu Mẫu (.bin)

### Bước 1: Biên dịch
```bash
# Trong thư mục QuanLyThuVien_v3
javac -d out src/model/*.java src/manager/*.java src/gui/*.java src/Main.java src/GenerateSampleData.java
```

### Bước 2: Tạo dữ liệu
```bash
java -cp out GenerateSampleData
```

Kết quả:
- **books.bin** — 30 đầu sách (nhiều thể loại)
- **readers.bin** — 25 độc giả (tên, SĐT, email)
- **loans.bin** — 40 phiếu mượn:
  - 25 phiếu Đã Trả (tháng 1–4/2026)
  - 10 phiếu Đang Mượn (tháng 5/2026)
  - 5 phiếu Quá Hạn (tháng 3–4/2026)

### Bước 3: Chạy chương trình
```bash
java -cp out Main
```

> **Lưu ý:** File .bin cần nằm cùng thư mục với lệnh `java` được chạy (thư mục làm việc).

## Cấu Trúc Dự Án
```
QuanLyThuVien_v3/
├── src/
│   ├── Main.java
│   ├── GenerateSampleData.java     ← Tạo dữ liệu mẫu
│   ├── gui/LibraryGUI.java         ← Giao diện chính (light mode)
│   ├── manager/
│   │   ├── IManager.java
│   │   ├── BookManager.java
│   │   ├── ReaderManager.java
│   │   └── LoanManager.java
│   └── model/
│       ├── Book.java
│       ├── Reader.java
│       ├── LoanTicket.java
│       └── LoanStatus.java
└── HUONG_DAN.md
```

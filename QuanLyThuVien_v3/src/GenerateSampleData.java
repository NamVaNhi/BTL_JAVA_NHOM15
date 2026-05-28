import model.Book;
import model.LoanStatus;
import model.LoanTicket;
import model.Reader;

import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Chương trình tạo dữ liệu mẫu cho books.bin, readers.bin, loans.bin
 * Chạy: java -cp . GenerateSampleData
 * (sau khi biên dịch tất cả các file)
 */
public class GenerateSampleData {

    public static void main(String[] args) throws Exception {
        generateBooks("books.bin");
        generateReaders("readers.bin");
        generateLoans("loans.bin");
        System.out.println("=== Tạo dữ liệu mẫu thành công! ===");
        System.out.println("  books.bin   : 30 đầu sách");
        System.out.println("  readers.bin : 25 độc giả");
        System.out.println("  loans.bin   : 40 phiếu mượn");
    }

    // =====================================================================
    // SÁCH — 30 cuốn
    // =====================================================================
    static void generateBooks(String path) throws Exception {
        List<Book> books = new ArrayList<>();
        Object[][] data = {
            // {bookId, title, author, category, total, available}
            {"B001", "Lập Trình Java Cơ Bản", "Nguyễn Văn An", "Công Nghệ", 5, 3},
            {"B002", "Cấu Trúc Dữ Liệu Và Giải Thuật", "Trần Thị Bình", "Công Nghệ", 4, 2},
            {"B003", "Học Máy Thực Hành", "Lê Minh Cường", "Công Nghệ", 3, 1},
            {"B004", "Thiết Kế Hướng Đối Tượng", "Phạm Thị Dung", "Công Nghệ", 6, 4},
            {"B005", "Cơ Sở Dữ Liệu Nâng Cao", "Hoàng Văn Em", "Công Nghệ", 4, 0},
            {"B006", "Trí Tuệ Nhân Tạo Nhập Môn", "Vũ Thị Phương", "Công Nghệ", 5, 3},
            {"B007", "Mạng Máy Tính Và Truyền Thông", "Đặng Minh Giang", "Công Nghệ", 3, 2},
            {"B008", "Python Lập Trình Nâng Cao", "Bùi Thị Hoa", "Công Nghệ", 7, 5},
            {"B009", "Kiến Trúc Phần Mềm", "Lý Văn Inh", "Công Nghệ", 2, 2},
            {"B010", "An Toàn Thông Tin", "Ngô Thị Kim", "Công Nghệ", 4, 3},
            {"B011", "Truyện Kiều", "Nguyễn Du", "Văn Học", 10, 7},
            {"B012", "Số Đỏ", "Vũ Trọng Phụng", "Văn Học", 6, 5},
            {"B013", "Tắt Đèn", "Ngô Tất Tố", "Văn Học", 5, 4},
            {"B014", "Chí Phèo", "Nam Cao", "Văn Học", 8, 6},
            {"B015", "Lão Hạc", "Nam Cao", "Văn Học", 4, 3},
            {"B016", "Dế Mèn Phiêu Lưu Ký", "Tô Hoài", "Thiếu Nhi", 12, 9},
            {"B017", "Hoàng Tử Bé", "Antoine de Saint-Exupéry", "Thiếu Nhi", 8, 5},
            {"B018", "Harry Potter Và Hòn Đá Phù Thủy", "J.K. Rowling", "Thiếu Nhi", 5, 2},
            {"B019", "Conan Thám Tử (Tập 1)", "Gosho Aoyama", "Thiếu Nhi", 10, 8},
            {"B020", "Doraemon (Tập 1)", "Fujiko F. Fujio", "Thiếu Nhi", 15, 12},
            {"B021", "Kinh Tế Học Vĩ Mô", "Phạm Văn Long", "Kinh Tế", 6, 4},
            {"B022", "Quản Trị Doanh Nghiệp", "Trần Minh Nam", "Kinh Tế", 5, 3},
            {"B023", "Marketing Căn Bản", "Lê Thị Oanh", "Kinh Tế", 7, 5},
            {"B024", "Tài Chính Doanh Nghiệp", "Hoàng Văn Phước", "Kinh Tế", 4, 2},
            {"B025", "Kế Toán Tài Chính", "Vũ Thị Quyên", "Kinh Tế", 5, 4},
            {"B026", "Lịch Sử Việt Nam", "Nguyễn Thị Roan", "Lịch Sử", 8, 6},
            {"B027", "Văn Minh Thế Giới", "Đặng Văn Sơn", "Lịch Sử", 6, 5},
            {"B028", "Địa Lý Việt Nam", "Bùi Thị Tâm", "Địa Lý", 5, 4},
            {"B029", "Sinh Học Đại Cương", "Lý Thị Uyên", "Khoa Học", 4, 3},
            {"B030", "Vật Lý Đại Cương", "Ngô Văn Vinh", "Khoa Học", 6, 4},
        };
        for (Object[] row : data) {
            books.add(new Book(
                (String) row[0], (String) row[1], (String) row[2],
                (String) row[3], (int) row[4], (int) row[5]
            ));
        }
        saveToFile(path, books);
        System.out.println("[OK] " + path + " — " + books.size() + " cuốn sách");
    }

    // =====================================================================
    // ĐỘC GIẢ — 25 người
    // =====================================================================
    static void generateReaders(String path) throws Exception {
        List<Reader> readers = new ArrayList<>();
        Object[][] data = {
            {"R001", "Nguyễn Minh Anh",    "0912345678", "minhanh@gmail.com"},
            {"R002", "Trần Thị Bảo",        "0923456789", "baotran@gmail.com"},
            {"R003", "Lê Quốc Cường",       "0934567890", "cuongle@gmail.com"},
            {"R004", "Phạm Ngọc Duyên",     "0945678901", "duyenpham@yahoo.com"},
            {"R005", "Hoàng Thị Ém",        "0956789012", "emhoang@gmail.com"},
            {"R006", "Vũ Văn Phú",          "0967890123", "phuvu@gmail.com"},
            {"R007", "Đặng Thị Giang",      "0978901234", "giangdang@gmail.com"},
            {"R008", "Bùi Minh Hải",        "0989012345", "haibui@gmail.com"},
            {"R009", "Lý Thị Ích",          "0990123456", "ichly@gmail.com"},
            {"R010", "Ngô Văn Kiên",        "0901234567", "kianngo@gmail.com"},
            {"R011", "Đinh Thị Lan",        "0911111111", "landinhh@gmail.com"},
            {"R012", "Cao Văn Minh",        "0922222222", "minhcao@gmail.com"},
            {"R013", "Phan Thị Nga",        "0933333333", "ngaphan@gmail.com"},
            {"R014", "Trương Văn Oanh",     "0944444444", "oanhtruong@gmail.com"},
            {"R015", "Hồ Thị Phúc",         "0955555555", "phucho@gmail.com"},
            {"R016", "Dương Minh Quang",    "0966666666", "quangduong@gmail.com"},
            {"R017", "Mai Thị Rin",         "0977777777", "rinmai@gmail.com"},
            {"R018", "Lưu Văn Sơn",         "0988888888", "sonluu@gmail.com"},
            {"R019", "Tô Thị Tâm",          "0999999999", "tamto@gmail.com"},
            {"R020", "Đoàn Văn Uy",         "0900000001", "uydoan@gmail.com"},
            {"R021", "Kiều Thị Vân",        "0911000001", "vankieu@gmail.com"},
            {"R022", "Nghiêm Văn Xanh",     "0922000002", "xanhnghiem@gmail.com"},
            {"R023", "Từ Thị Yến",          "0933000003", "yentu@gmail.com"},
            {"R024", "Châu Văn Zính",       "0944000004", "zinhchau@gmail.com"},
            {"R025", "Mạc Thị Ánh",         "0955000005", "anhmac@gmail.com"},
        };
        for (Object[] row : data) {
            readers.add(new Reader((String)row[0], (String)row[1], (String)row[2], (String)row[3]));
        }
        saveToFile(path, readers);
        System.out.println("[OK] " + path + " — " + readers.size() + " độc giả");
    }

    // =====================================================================
    // PHIẾU MƯỢN — 40 phiếu
    // =====================================================================
    static void generateLoans(String path) throws Exception {
        List<LoanTicket> loans = new ArrayList<>();

        // Đã trả (25 phiếu)
        Object[][] returned = {
            {"P001", "R001", "B001", "2026-01-05", "2026-01-19", "2026-01-18"},
            {"P002", "R002", "B011", "2026-01-06", "2026-01-20", "2026-01-20"},
            {"P003", "R003", "B016", "2026-01-08", "2026-01-22", "2026-01-21"},
            {"P004", "R004", "B021", "2026-01-10", "2026-01-24", "2026-01-23"},
            {"P005", "R005", "B026", "2026-01-12", "2026-01-26", "2026-01-25"},
            {"P006", "R006", "B002", "2026-01-15", "2026-01-29", "2026-01-28"},
            {"P007", "R007", "B012", "2026-01-17", "2026-01-31", "2026-01-30"},
            {"P008", "R008", "B017", "2026-01-20", "2026-02-03", "2026-02-02"},
            {"P009", "R009", "B022", "2026-01-22", "2026-02-05", "2026-02-04"},
            {"P010", "R010", "B027", "2026-01-25", "2026-02-08", "2026-02-07"},
            {"P011", "R011", "B003", "2026-02-01", "2026-02-15", "2026-02-14"},
            {"P012", "R012", "B013", "2026-02-03", "2026-02-17", "2026-02-17"},
            {"P013", "R013", "B018", "2026-02-05", "2026-02-19", "2026-02-18"},
            {"P014", "R014", "B023", "2026-02-08", "2026-02-22", "2026-02-21"},
            {"P015", "R015", "B028", "2026-02-10", "2026-02-24", "2026-02-24"},
            {"P016", "R016", "B004", "2026-02-15", "2026-03-01", "2026-02-28"},
            {"P017", "R017", "B014", "2026-02-17", "2026-03-03", "2026-03-02"},
            {"P018", "R018", "B019", "2026-02-20", "2026-03-06", "2026-03-05"},
            {"P019", "R019", "B024", "2026-03-01", "2026-03-15", "2026-03-14"},
            {"P020", "R020", "B029", "2026-03-05", "2026-03-19", "2026-03-18"},
            {"P021", "R021", "B006", "2026-03-10", "2026-03-24", "2026-03-23"},
            {"P022", "R022", "B015", "2026-03-12", "2026-03-26", "2026-03-26"},
            {"P023", "R023", "B020", "2026-03-15", "2026-03-29", "2026-03-28"},
            {"P024", "R024", "B025", "2026-03-18", "2026-04-01", "2026-03-31"},
            {"P025", "R025", "B030", "2026-03-20", "2026-04-03", "2026-04-02"},
        };

        for (Object[] row : returned) {
            LoanTicket t = new LoanTicket(
                (String)row[0], (String)row[1], (String)row[2],
                LocalDate.parse((String)row[3]), LocalDate.parse((String)row[4]), null
            );
            t.setStatus(LoanStatus.DA_TRA);
            t.setReturnDate(LocalDate.parse((String)row[5]));
            loans.add(t);
        }

        // Đang mượn (10 phiếu)
        Object[][] active = {
            {"P026", "R001", "B007", "2026-05-01", "2026-05-29"},
            {"P027", "R002", "B008", "2026-05-05", "2026-06-02"},
            {"P028", "R003", "B009", "2026-05-08", "2026-06-05"},
            {"P029", "R004", "B010", "2026-05-10", "2026-06-07"},
            {"P030", "R005", "B029", "2026-05-12", "2026-06-09"},
            {"P031", "R006", "B030", "2026-05-15", "2026-06-12"},
            {"P032", "R007", "B001", "2026-05-18", "2026-06-15"},
            {"P033", "R008", "B011", "2026-05-20", "2026-06-17"},
            {"P034", "R009", "B016", "2026-05-22", "2026-06-19"},
            {"P035", "R010", "B021", "2026-05-25", "2026-06-22"},
        };

        for (Object[] row : active) {
            LoanTicket t = new LoanTicket(
                (String)row[0], (String)row[1], (String)row[2],
                LocalDate.parse((String)row[3]), LocalDate.parse((String)row[4]), null
            );
            t.setStatus(LoanStatus.DANG_MUON);
            loans.add(t);
        }

        // Quá hạn (5 phiếu)
        Object[][] overdue = {
            {"P036", "R011", "B002", "2026-03-01", "2026-03-15"},
            {"P037", "R012", "B005", "2026-03-05", "2026-03-19"},
            {"P038", "R013", "B006", "2026-04-01", "2026-04-15"},
            {"P039", "R014", "B022", "2026-04-10", "2026-04-24"},
            {"P040", "R015", "B023", "2026-04-15", "2026-04-29"},
        };

        for (Object[] row : overdue) {
            LoanTicket t = new LoanTicket(
                (String)row[0], (String)row[1], (String)row[2],
                LocalDate.parse((String)row[3]), LocalDate.parse((String)row[4]), null
            );
            t.setStatus(LoanStatus.QUA_HAN);
            loans.add(t);
        }

        saveToFile(path, loans);
        System.out.println("[OK] " + path + " — " + loans.size() + " phiếu mượn (25 đã trả, 10 đang mượn, 5 quá hạn)");
    }

    @SuppressWarnings("unchecked")
    static <T> void saveToFile(String path, List<T> data) throws Exception {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(path))) {
            oos.writeObject(data);
        }
    }
}

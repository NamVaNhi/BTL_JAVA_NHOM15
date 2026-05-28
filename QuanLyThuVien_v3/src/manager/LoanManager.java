package manager;

import model.LoanTicket;
import model.LoanStatus;
import model.Book;
import model.Reader;
import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class LoanManager implements IManager<LoanTicket> {
    private static final String FILE_NAME = "loans.bin";
    private List<LoanTicket> loans;

    private BookManager bookManager;
    private ReaderManager readerManager;

    // [SỬA] Nhận cả readerManager để validate
    public LoanManager(BookManager bookManager, ReaderManager readerManager) {
        this.bookManager = bookManager;
        this.readerManager = readerManager;
        loans = new ArrayList<>();
        loadFromFile();
    }

    @SuppressWarnings("unchecked")
    private void loadFromFile() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            loans = (List<LoanTicket>) ois.readObject();
        } catch (Exception e) {
            loans = new ArrayList<>();
        }
    }

    private boolean saveToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(loans);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public enum BorrowResult {
        SUCCESS,
        DUPLICATE_TICKET_ID,
        BOOK_NOT_FOUND,
        BOOK_UNAVAILABLE,
        READER_NOT_FOUND,          // [MỚI] Validate độc giả
        INVALID_DATE,              // [MỚI] Validate ngày
        READER_ALREADY_HAS_BOOK   // [MỚI] Độc giả đang mượn cuốn này rồi
    }

    // [SỬA TOÀN BỘ] Trả về enum chi tiết thay vì boolean
    public BorrowResult borrowBook(LoanTicket ticket) {
        // 1. Kiểm tra trùng mã phiếu
        if (loans.stream().anyMatch(t -> t.getTicketId().equalsIgnoreCase(ticket.getTicketId()))) {
            return BorrowResult.DUPLICATE_TICKET_ID;
        }

        // 2. Validate độc giả tồn tại
        Reader reader = readerManager.getReaderById(ticket.getReaderId());
        if (reader == null) {
            return BorrowResult.READER_NOT_FOUND;
        }

        // 3. Validate sách tồn tại và còn trên kệ
        Book book = bookManager.getBookById(ticket.getBookId());
        if (book == null) {
            return BorrowResult.BOOK_NOT_FOUND;
        }
        if (book.getAvailableQuantity() <= 0) {
            return BorrowResult.BOOK_UNAVAILABLE;
        }

        // 4. [MỚI] Validate ngày: hạn trả phải sau ngày mượn
        if (!ticket.getDueDate().isAfter(ticket.getBorrowDate())) {
            return BorrowResult.INVALID_DATE;
        }

        // 5. [MỚI] Kiểm tra độc giả đang mượn cuốn này chưa trả
        boolean alreadyHasBook = loans.stream().anyMatch(t ->
                t.getReaderId().equalsIgnoreCase(ticket.getReaderId())
                        && t.getBookId().equalsIgnoreCase(ticket.getBookId())
                        && t.getStatus() != LoanStatus.DA_TRA
        );
        if (alreadyHasBook) {
            return BorrowResult.READER_ALREADY_HAS_BOOK;
        }

        // 6. Trừ số lượng sách
        book.setAvailableQuantity(book.getAvailableQuantity() - 1);
        bookManager.edit(book);

        // 7. Gán trạng thái và lưu phiếu
        ticket.setStatus(LoanStatus.DANG_MUON);
        loans.add(ticket);
        saveToFile();
        return BorrowResult.SUCCESS;
    }

    // [SỬA] Giữ lại add() cho interface, nhưng delegate sang borrowBook
    @Override
    public boolean add(LoanTicket ticket) {
        return borrowBook(ticket) == BorrowResult.SUCCESS;
    }

    // [SỬA] Trả sách: ghi nhận ngày trả thực tế
    public boolean returnBook(String ticketId) {
        for (LoanTicket t : loans) {
            if (t.getTicketId().equalsIgnoreCase(ticketId) && t.getStatus() != LoanStatus.DA_TRA) {
                t.setStatus(LoanStatus.DA_TRA);
                t.setReturnDate(LocalDate.now()); // [MỚI] Lưu ngày trả thực tế

                Book book = bookManager.getBookById(t.getBookId());
                if (book != null) {
                    // [SỬA] Không được vượt quá totalQuantity khi cộng lại
                    int newAvail = Math.min(book.getAvailableQuantity() + 1, book.getTotalQuantity());
                    book.setAvailableQuantity(newAvail);
                    bookManager.edit(book);
                }
                return saveToFile();
            }
        }
        return false;
    }

    // [SỬA] Xóa phiếu: chỉ xóa phiếu đã trả, không xóa phiếu đang mượn
    @Override
    public boolean delete(String id) {
        LoanTicket ticket = loans.stream()
                .filter(t -> t.getTicketId().equalsIgnoreCase(id))
                .findFirst().orElse(null);

        if (ticket == null) return false;

        // [SỬA] Không cho xóa phiếu đang mượn hoặc quá hạn
        if (ticket.getStatus() != LoanStatus.DA_TRA) {
            return false;
        }

        loans.remove(ticket);
        return saveToFile();
    }

    // [MỚI] Buộc xóa phiếu (dành cho admin, kèm hoàn sách)
    public boolean forceDelete(String id) {
        LoanTicket ticket = loans.stream()
                .filter(t -> t.getTicketId().equalsIgnoreCase(id))
                .findFirst().orElse(null);
        if (ticket == null) return false;

        // Nếu chưa trả thì hoàn lại số lượng sách
        if (ticket.getStatus() != LoanStatus.DA_TRA) {
            Book book = bookManager.getBookById(ticket.getBookId());
            if (book != null) {
                int newAvail = Math.min(book.getAvailableQuantity() + 1, book.getTotalQuantity());
                book.setAvailableQuantity(newAvail);
                bookManager.edit(book);
            }
        }
        loans.remove(ticket);
        return saveToFile();
    }

    // Tự động cập nhật trạng thái quá hạn
    public void updateOverdueStatus() {
        boolean changed = false;
        LocalDate today = LocalDate.now();
        for (LoanTicket t : loans) {
            if (t.getStatus() == LoanStatus.DANG_MUON && today.isAfter(t.getDueDate())) {
                t.setStatus(LoanStatus.QUA_HAN);
                changed = true;
            }
        }
        if (changed) saveToFile();
    }

    @Override
    public boolean edit(LoanTicket item) {
        // Không hỗ trợ sửa trực tiếp phiếu mượn
        return false;
    }

    @Override
    public List<LoanTicket> getAll() {
        updateOverdueStatus();
        return new ArrayList<>(loans);
    }

    public List<LoanTicket> getActiveLoans() {
        return loans.stream()
                .filter(t -> t.getStatus() != LoanStatus.DA_TRA)
                .collect(Collectors.toList());
    }

    public List<LoanTicket> getOverdueLoans() {
        updateOverdueStatus();
        return loans.stream()
                .filter(t -> t.getStatus() == LoanStatus.QUA_HAN)
                .collect(Collectors.toList());
    }

    // [MỚI] Tìm kiếm phiếu mượn theo mã độc giả
    public List<LoanTicket> getLoansByReader(String readerId) {
        return loans.stream()
                .filter(t -> t.getReaderId().equalsIgnoreCase(readerId))
                .collect(Collectors.toList());
    }
}

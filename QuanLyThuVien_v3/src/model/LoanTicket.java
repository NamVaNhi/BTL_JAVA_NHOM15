package model;

import java.io.Serializable;
import java.time.LocalDate;

public class LoanTicket implements Serializable {
    private static final long serialVersionUID = 1L;

    private String ticketId;
    private String readerId;
    private String bookId;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private LocalDate returnDate; // [SỬA] Thêm ngày trả thực tế
    private LoanStatus status;

    public LoanTicket() {}

    public LoanTicket(String ticketId, String readerId, String bookId,
                      LocalDate borrowDate, LocalDate dueDate, LoanStatus status) {
        this.ticketId = ticketId;
        this.readerId = readerId;
        this.bookId = bookId;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.status = status;
        this.returnDate = null;
    }

    public String getTicketId() { return ticketId; }
    public void setTicketId(String ticketId) { this.ticketId = ticketId; }
    public String getReaderId() { return readerId; }
    public void setReaderId(String readerId) { this.readerId = readerId; }
    public String getBookId() { return bookId; }
    public void setBookId(String bookId) { this.bookId = bookId; }
    public LocalDate getBorrowDate() { return borrowDate; }
    public void setBorrowDate(LocalDate borrowDate) { this.borrowDate = borrowDate; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }
    public LoanStatus getStatus() { return status; }
    public void setStatus(LoanStatus status) { this.status = status; }

    @Override
    public String toString() {
        return "LoanTicket [MaPhieu=" + ticketId + ", MaDocGia=" + readerId +
                ", MaSach=" + bookId + ", NgayMuon=" + borrowDate +
                ", HanTra=" + dueDate + ", TrangThai=" + status + "]";
    }
}

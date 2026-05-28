package manager;

import model.Book;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class BookManager implements IManager<Book> {
    private static final String FILE_NAME = "books.bin";
    private List<Book> books;

    public BookManager() {
        books = new ArrayList<>();
        loadFromFile();
    }

    @SuppressWarnings("unchecked")
    private void loadFromFile() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            books = (List<Book>) ois.readObject();
        } catch (Exception e) {
            books = new ArrayList<>();
        }
    }

    private boolean saveToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(books);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public boolean add(Book item) {
        // [SỬA] Validate: tổng số lượng phải >= số lượng sẵn có
        if (item.getAvailableQuantity() > item.getTotalQuantity()) {
            return false;
        }
        if (item.getTotalQuantity() < 0 || item.getAvailableQuantity() < 0) {
            return false;
        }
        if (books.stream().anyMatch(b -> b.getBookId().equalsIgnoreCase(item.getBookId()))) {
            return false; // Trùng ID
        }
        books.add(item);
        return saveToFile();
    }

    @Override
    public boolean edit(Book item) {
        // [SỬA] Validate: availableQuantity không được vượt quá totalQuantity
        if (item.getAvailableQuantity() > item.getTotalQuantity()) {
            return false;
        }
        if (item.getTotalQuantity() < 0 || item.getAvailableQuantity() < 0) {
            return false;
        }
        for (int i = 0; i < books.size(); i++) {
            if (books.get(i).getBookId().equalsIgnoreCase(item.getBookId())) {
                books.set(i, item);
                return saveToFile();
            }
        }
        return false;
    }

    @Override
    public boolean delete(String id) {
        if (books.removeIf(b -> b.getBookId().equalsIgnoreCase(id))) {
            return saveToFile();
        }
        return false;
    }

    @Override
    public List<Book> getAll() {
        return new ArrayList<>(books);
    }

    public List<Book> searchByTitle(String keyword) {
        return books.stream()
                .filter(b -> b.getTitle().toLowerCase().contains(keyword.toLowerCase()))
                .collect(Collectors.toList());
    }

    public List<Book> searchByAuthor(String keyword) {
        return books.stream()
                .filter(b -> b.getAuthor().toLowerCase().contains(keyword.toLowerCase()))
                .collect(Collectors.toList());
    }

    public List<Book> filterByCategory(String category) {
        return books.stream()
                .filter(b -> b.getCategory().equalsIgnoreCase(category))
                .collect(Collectors.toList());
    }

    public Book getBookById(String id) {
        return books.stream()
                .filter(b -> b.getBookId().equalsIgnoreCase(id))
                .findFirst()
                .orElse(null);
    }

    // [MỚI] Kiểm tra sách có phiếu mượn đang hoạt động không (dùng trước khi xóa)
    public boolean hasActiveLoans(String bookId, LoanManager loanManager) {
        return loanManager.getActiveLoans().stream()
                .anyMatch(t -> t.getBookId().equalsIgnoreCase(bookId));
    }
}

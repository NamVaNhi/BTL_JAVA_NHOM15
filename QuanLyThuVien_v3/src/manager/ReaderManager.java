package manager;

import model.Reader;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class ReaderManager implements IManager<Reader> {
    private static final String FILE_NAME = "readers.bin";
    private List<Reader> readers;

    // [SỬA] Regex validate email và phone
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[0-9]{9,11}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$");

    public ReaderManager() {
        readers = new ArrayList<>();
        loadFromFile();
    }

    @SuppressWarnings("unchecked")
    private void loadFromFile() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            readers = (List<Reader>) ois.readObject();
        } catch (Exception e) {
            readers = new ArrayList<>();
        }
    }

    private boolean saveToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(readers);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public boolean add(Reader item) {
        if (readers.stream().anyMatch(r -> r.getReaderId().equalsIgnoreCase(item.getReaderId()))) {
            return false; // Trùng ID
        }
        // [SỬA] Kiểm tra trùng số điện thoại
        if (!item.getPhone().isEmpty() && readers.stream().anyMatch(r -> r.getPhone().equals(item.getPhone()))) {
            return false;
        }
        readers.add(item);
        return saveToFile();
    }

    @Override
    public boolean edit(Reader item) {
        // [SỬA] Kiểm tra trùng số điện thoại với người khác
        boolean phoneDuplicate = readers.stream()
                .anyMatch(r -> !r.getReaderId().equalsIgnoreCase(item.getReaderId())
                        && !item.getPhone().isEmpty()
                        && r.getPhone().equals(item.getPhone()));
        if (phoneDuplicate) return false;

        for (int i = 0; i < readers.size(); i++) {
            if (readers.get(i).getReaderId().equalsIgnoreCase(item.getReaderId())) {
                readers.set(i, item);
                return saveToFile();
            }
        }
        return false;
    }

    @Override
    public boolean delete(String id) {
        if (readers.removeIf(r -> r.getReaderId().equalsIgnoreCase(id))) {
            return saveToFile();
        }
        return false;
    }

    @Override
    public List<Reader> getAll() {
        return new ArrayList<>(readers);
    }

    public List<Reader> searchByName(String keyword) {
        return readers.stream()
                .filter(r -> r.getFullName().toLowerCase().contains(keyword.toLowerCase()))
                .collect(Collectors.toList());
    }

    public List<Reader> searchByPhone(String phone) {
        return readers.stream()
                .filter(r -> r.getPhone().contains(phone))
                .collect(Collectors.toList());
    }

    public Reader getReaderById(String id) {
        return readers.stream()
                .filter(r -> r.getReaderId().equalsIgnoreCase(id))
                .findFirst()
                .orElse(null);
    }

    // [MỚI] Validate dữ liệu đầu vào
    public String validate(Reader r) {
        if (r.getReaderId() == null || r.getReaderId().trim().isEmpty())
            return "Mã độc giả không được để trống!";
        if (r.getFullName() == null || r.getFullName().trim().isEmpty())
            return "Họ tên không được để trống!";
        if (!r.getPhone().isEmpty() && !PHONE_PATTERN.matcher(r.getPhone()).matches())
            return "Số điện thoại không hợp lệ (9-11 chữ số)!";
        if (!r.getEmail().isEmpty() && !EMAIL_PATTERN.matcher(r.getEmail()).matches())
            return "Địa chỉ email không hợp lệ!";
        return null; // null = hợp lệ
    }

    // [MỚI] Kiểm tra độc giả có phiếu mượn đang hoạt động không (dùng trước khi xóa)
    public boolean hasActiveLoans(String readerId, LoanManager loanManager) {
        return loanManager.getActiveLoans().stream()
                .anyMatch(t -> t.getReaderId().equalsIgnoreCase(readerId));
    }
}

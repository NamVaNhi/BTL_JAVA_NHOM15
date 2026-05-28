package model;

import java.io.Serializable;

public class Reader implements Serializable {
    private static final long serialVersionUID = 1L;

    private String readerId;
    private String fullName;
    private String phone;
    private String email;

    public Reader() {}

    public Reader(String readerId, String fullName, String phone, String email) {
        this.readerId = readerId;
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
    }

    public String getReaderId() { return readerId; }
    public void setReaderId(String readerId) { this.readerId = readerId; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    @Override
    public String toString() {
        return "Reader [Ma=" + readerId + ", Ten=" + fullName + ", SDT=" + phone + ", Email=" + email + "]";
    }
}

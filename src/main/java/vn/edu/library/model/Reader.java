package vn.edu.library.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "Readers")
public class Reader {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String readerId;

    @Column(nullable = false, length = 100)
    private String fullName;

    @Column(length = 100)
    private String email;

    @Column(length = 15)
    private String phone;

    @Column(length = 200)
    private String address;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CardStatus cardStatus = CardStatus.ACTIVE;

    @Column(nullable = false)
    private double debt = 0.0;

    @Column
    private LocalDate cardExpiryDate;

    @Column(updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    public enum CardStatus { ACTIVE, LOCKED, EXPIRED }

    
    public Reader() {}

    
    public Long getId() { return id; }
    public String getReaderId() { return readerId; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }
    public CardStatus getCardStatus() { return cardStatus; }
    public double getDebt() { return debt; }
    public LocalDate getCardExpiryDate() { return cardExpiryDate; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public User getUser() { return user; }

    
    public void setId(Long id) { this.id = id; }
    public void setReaderId(String readerId) { this.readerId = readerId; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setAddress(String address) { this.address = address; }
    public void setCardStatus(CardStatus cardStatus) { this.cardStatus = cardStatus; }
    public void setDebt(double debt) { this.debt = debt; }
    public void setCardExpiryDate(LocalDate cardExpiryDate) { this.cardExpiryDate = cardExpiryDate; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setUser(User user) { this.user = user; }

    
    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id;
        private String readerId, fullName, email, phone, address;
        private CardStatus cardStatus = CardStatus.ACTIVE;
        private double debt = 0.0;
        private LocalDate cardExpiryDate;
        private LocalDateTime createdAt = LocalDateTime.now();
        private User user;

        public Builder id(Long v) { this.id = v; return this; }
        public Builder readerId(String v) { this.readerId = v; return this; }
        public Builder fullName(String v) { this.fullName = v; return this; }
        public Builder email(String v) { this.email = v; return this; }
        public Builder phone(String v) { this.phone = v; return this; }
        public Builder address(String v) { this.address = v; return this; }
        public Builder cardStatus(CardStatus v) { this.cardStatus = v; return this; }
        public Builder debt(double v) { this.debt = v; return this; }
        public Builder cardExpiryDate(LocalDate v) { this.cardExpiryDate = v; return this; }
        public Builder createdAt(LocalDateTime v) { this.createdAt = v; return this; }
        public Builder user(User v) { this.user = v; return this; }

        public Reader build() {
            Reader r = new Reader();
            r.id = id; r.readerId = readerId; r.fullName = fullName;
            r.email = email; r.phone = phone; r.address = address;
            r.cardStatus = cardStatus; r.debt = debt;
            r.cardExpiryDate = cardExpiryDate; r.createdAt = createdAt; r.user = user;
            return r;
        }
    }

    @Override
    public String toString() {
        return "Reader{id=" + id + ", readerId='" + readerId + "', fullName='" + fullName + "'}";
    }
}

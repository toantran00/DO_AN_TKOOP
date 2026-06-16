package vn.edu.library.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "Penalties")
public class Penalty {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String penaltyId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "borrow_ticket_id", nullable = false)
    private BorrowTicket borrowTicket;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reader_id", nullable = false)
    private Reader reader;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @Column(nullable = false)
    private int overdueDays = 0;

    @Column(nullable = false)
    private double overdueRate = 2000.0;

    @Column(nullable = false)
    private double overdueFine = 0.0;

    @Enumerated(EnumType.STRING)
    private DamageLevel damageLevel = DamageLevel.NONE;

    @Column(nullable = false)
    private double compensationFee = 0.0;

    @Column(nullable = false)
    private double totalFine = 0.0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PenaltyStatus status = PenaltyStatus.UNPAID;

    @Column(length = 500)
    private String reason;

    @Column
    private LocalDate penaltyDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "confirmed_by")
    private User confirmedBy;

    @Column(updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public enum DamageLevel { NONE, LIGHT, MEDIUM, HEAVY, LOST }
    public enum PenaltyStatus { UNPAID, PAID }

    
    public Penalty() {}

    
    public double calculateOverdueFine(int days) { return days * overdueRate; }

    public double calculateCompensation(double bookValue, DamageLevel level) {
        return switch (level) {
            case LIGHT -> bookValue * 0.3;
            case MEDIUM -> bookValue * 0.6;
            case HEAVY -> bookValue * 1.0;
            case LOST -> bookValue * 1.5;
            default -> 0.0;
        };
    }

    
    public Long getId() { return id; }
    public String getPenaltyId() { return penaltyId; }
    public BorrowTicket getBorrowTicket() { return borrowTicket; }
    public Reader getReader() { return reader; }
    public Book getBook() { return book; }
    public int getOverdueDays() { return overdueDays; }
    public double getOverdueRate() { return overdueRate; }
    public double getOverdueFine() { return overdueFine; }
    public DamageLevel getDamageLevel() { return damageLevel; }
    public double getCompensationFee() { return compensationFee; }
    public double getTotalFine() { return totalFine; }
    public PenaltyStatus getStatus() { return status; }
    public String getReason() { return reason; }
    public LocalDate getPenaltyDate() { return penaltyDate; }
    public User getConfirmedBy() { return confirmedBy; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    
    public void setId(Long id) { this.id = id; }
    public void setPenaltyId(String penaltyId) { this.penaltyId = penaltyId; }
    public void setBorrowTicket(BorrowTicket borrowTicket) { this.borrowTicket = borrowTicket; }
    public void setReader(Reader reader) { this.reader = reader; }
    public void setBook(Book book) { this.book = book; }
    public void setOverdueDays(int overdueDays) { this.overdueDays = overdueDays; }
    public void setOverdueRate(double overdueRate) { this.overdueRate = overdueRate; }
    public void setOverdueFine(double overdueFine) { this.overdueFine = overdueFine; }
    public void setDamageLevel(DamageLevel damageLevel) { this.damageLevel = damageLevel; }
    public void setCompensationFee(double compensationFee) { this.compensationFee = compensationFee; }
    public void setTotalFine(double totalFine) { this.totalFine = totalFine; }
    public void setStatus(PenaltyStatus status) { this.status = status; }
    public void setReason(String reason) { this.reason = reason; }
    public void setPenaltyDate(LocalDate penaltyDate) { this.penaltyDate = penaltyDate; }
    public void setConfirmedBy(User confirmedBy) { this.confirmedBy = confirmedBy; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    
    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id;
        private String penaltyId, reason;
        private BorrowTicket borrowTicket;
        private Reader reader;
        private Book book;
        private int overdueDays = 0;
        private double overdueRate = 2000.0, overdueFine = 0.0, compensationFee = 0.0, totalFine = 0.0;
        private DamageLevel damageLevel = DamageLevel.NONE;
        private PenaltyStatus status = PenaltyStatus.UNPAID;
        private LocalDate penaltyDate;
        private User confirmedBy;
        private LocalDateTime createdAt = LocalDateTime.now();

        public Builder id(Long v) { this.id = v; return this; }
        public Builder penaltyId(String v) { this.penaltyId = v; return this; }
        public Builder borrowTicket(BorrowTicket v) { this.borrowTicket = v; return this; }
        public Builder reader(Reader v) { this.reader = v; return this; }
        public Builder book(Book v) { this.book = v; return this; }
        public Builder overdueDays(int v) { this.overdueDays = v; return this; }
        public Builder overdueRate(double v) { this.overdueRate = v; return this; }
        public Builder overdueFine(double v) { this.overdueFine = v; return this; }
        public Builder damageLevel(DamageLevel v) { this.damageLevel = v; return this; }
        public Builder compensationFee(double v) { this.compensationFee = v; return this; }
        public Builder totalFine(double v) { this.totalFine = v; return this; }
        public Builder status(PenaltyStatus v) { this.status = v; return this; }
        public Builder reason(String v) { this.reason = v; return this; }
        public Builder penaltyDate(LocalDate v) { this.penaltyDate = v; return this; }
        public Builder confirmedBy(User v) { this.confirmedBy = v; return this; }
        public Builder createdAt(LocalDateTime v) { this.createdAt = v; return this; }

        public Penalty build() {
            Penalty p = new Penalty();
            p.id = id; p.penaltyId = penaltyId; p.borrowTicket = borrowTicket;
            p.reader = reader; p.book = book; p.overdueDays = overdueDays;
            p.overdueRate = overdueRate; p.overdueFine = overdueFine;
            p.damageLevel = damageLevel; p.compensationFee = compensationFee;
            p.totalFine = totalFine; p.status = status; p.reason = reason;
            p.penaltyDate = penaltyDate; p.confirmedBy = confirmedBy; p.createdAt = createdAt;
            return p;
        }
    }
}

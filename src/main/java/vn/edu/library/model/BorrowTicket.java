package vn.edu.library.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "BorrowTickets")
public class BorrowTicket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String borrowTicketId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reader_id", nullable = false)
    private Reader reader;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "librarian_id")
    private User librarian;

    @Column(nullable = false)
    private LocalDate borrowDate;

    @Column(nullable = false)
    private LocalDate dueDate;

    private LocalDate returnDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BorrowStatus status = BorrowStatus.BORROWING;

    @Column(length = 500)
    private String notes;

    @Column(updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public enum BorrowStatus { BORROWING, RETURNED, OVERDUE, LOST }

    
    public BorrowTicket() {}

    
    public int calculateOverdueDays() {
        LocalDate compareDate = (returnDate != null) ? returnDate : LocalDate.now();
        if (compareDate.isAfter(dueDate)) {
            return (int) ChronoUnit.DAYS.between(dueDate, compareDate);
        }
        return 0;
    }

    
    public Long getId() { return id; }
    public String getBorrowTicketId() { return borrowTicketId; }
    public Reader getReader() { return reader; }
    public Book getBook() { return book; }
    public User getLibrarian() { return librarian; }
    public LocalDate getBorrowDate() { return borrowDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public BorrowStatus getStatus() { return status; }
    public String getNotes() { return notes; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    
    public void setId(Long id) { this.id = id; }
    public void setBorrowTicketId(String borrowTicketId) { this.borrowTicketId = borrowTicketId; }
    public void setReader(Reader reader) { this.reader = reader; }
    public void setBook(Book book) { this.book = book; }
    public void setLibrarian(User librarian) { this.librarian = librarian; }
    public void setBorrowDate(LocalDate borrowDate) { this.borrowDate = borrowDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }
    public void setStatus(BorrowStatus status) { this.status = status; }
    public void setNotes(String notes) { this.notes = notes; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    
    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id;
        private String borrowTicketId, notes;
        private Reader reader;
        private Book book;
        private User librarian;
        private LocalDate borrowDate, dueDate, returnDate;
        private BorrowStatus status = BorrowStatus.BORROWING;
        private LocalDateTime createdAt = LocalDateTime.now();

        public Builder id(Long v) { this.id = v; return this; }
        public Builder borrowTicketId(String v) { this.borrowTicketId = v; return this; }
        public Builder reader(Reader v) { this.reader = v; return this; }
        public Builder book(Book v) { this.book = v; return this; }
        public Builder librarian(User v) { this.librarian = v; return this; }
        public Builder borrowDate(LocalDate v) { this.borrowDate = v; return this; }
        public Builder dueDate(LocalDate v) { this.dueDate = v; return this; }
        public Builder returnDate(LocalDate v) { this.returnDate = v; return this; }
        public Builder status(BorrowStatus v) { this.status = v; return this; }
        public Builder notes(String v) { this.notes = v; return this; }
        public Builder createdAt(LocalDateTime v) { this.createdAt = v; return this; }

        public BorrowTicket build() {
            BorrowTicket t = new BorrowTicket();
            t.id = id; t.borrowTicketId = borrowTicketId; t.reader = reader;
            t.book = book; t.librarian = librarian; t.borrowDate = borrowDate;
            t.dueDate = dueDate; t.returnDate = returnDate; t.status = status;
            t.notes = notes; t.createdAt = createdAt;
            return t;
        }
    }
}

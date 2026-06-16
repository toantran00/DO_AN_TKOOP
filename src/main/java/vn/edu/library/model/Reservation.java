package vn.edu.library.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "Reservations")
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String reservationId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reader_id", nullable = false)
    private Reader reader;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @Column(nullable = false)
    private LocalDate reservationDate = LocalDate.now();

    @Column
    private LocalDate expiryDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReservationStatus status = ReservationStatus.PENDING;

    @Column(length = 500)
    private String notes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "processed_by")
    private User processedBy;

    @Column(updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public enum ReservationStatus { PENDING, APPROVED, REJECTED, CANCELLED, COMPLETED }

    
    public Reservation() {}

    
    public Long getId() { return id; }
    public String getReservationId() { return reservationId; }
    public Reader getReader() { return reader; }
    public Book getBook() { return book; }
    public LocalDate getReservationDate() { return reservationDate; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public ReservationStatus getStatus() { return status; }
    public String getNotes() { return notes; }
    public User getProcessedBy() { return processedBy; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    
    public void setId(Long id) { this.id = id; }
    public void setReservationId(String reservationId) { this.reservationId = reservationId; }
    public void setReader(Reader reader) { this.reader = reader; }
    public void setBook(Book book) { this.book = book; }
    public void setReservationDate(LocalDate reservationDate) { this.reservationDate = reservationDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }
    public void setStatus(ReservationStatus status) { this.status = status; }
    public void setNotes(String notes) { this.notes = notes; }
    public void setProcessedBy(User processedBy) { this.processedBy = processedBy; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    
    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id;
        private String reservationId, notes;
        private Reader reader;
        private Book book;
        private LocalDate reservationDate = LocalDate.now(), expiryDate;
        private ReservationStatus status = ReservationStatus.PENDING;
        private User processedBy;
        private LocalDateTime createdAt = LocalDateTime.now();

        public Builder id(Long v) { this.id = v; return this; }
        public Builder reservationId(String v) { this.reservationId = v; return this; }
        public Builder reader(Reader v) { this.reader = v; return this; }
        public Builder book(Book v) { this.book = v; return this; }
        public Builder reservationDate(LocalDate v) { this.reservationDate = v; return this; }
        public Builder expiryDate(LocalDate v) { this.expiryDate = v; return this; }
        public Builder status(ReservationStatus v) { this.status = v; return this; }
        public Builder notes(String v) { this.notes = v; return this; }
        public Builder processedBy(User v) { this.processedBy = v; return this; }
        public Builder createdAt(LocalDateTime v) { this.createdAt = v; return this; }

        public Reservation build() {
            Reservation r = new Reservation();
            r.id = id; r.reservationId = reservationId; r.reader = reader;
            r.book = book; r.reservationDate = reservationDate; r.expiryDate = expiryDate;
            r.status = status; r.notes = notes; r.processedBy = processedBy; r.createdAt = createdAt;
            return r;
        }
    }
}

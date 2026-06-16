package vn.edu.library.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "Waitlist")
public class Waitlist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String waitlistId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reader_id", nullable = false)
    private Reader reader;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @Column(nullable = false)
    private LocalDate requestDate = LocalDate.now();

    @Column(nullable = false)
    private int position = 1;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WaitlistStatus status = WaitlistStatus.WAITING;

    @Column(updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public enum WaitlistStatus { WAITING, NOTIFIED, CANCELLED }

    
    public Waitlist() {}

    
    public Long getId() { return id; }
    public String getWaitlistId() { return waitlistId; }
    public Reader getReader() { return reader; }
    public Book getBook() { return book; }
    public LocalDate getRequestDate() { return requestDate; }
    public int getPosition() { return position; }
    public WaitlistStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    
    public void setId(Long id) { this.id = id; }
    public void setWaitlistId(String waitlistId) { this.waitlistId = waitlistId; }
    public void setReader(Reader reader) { this.reader = reader; }
    public void setBook(Book book) { this.book = book; }
    public void setRequestDate(LocalDate requestDate) { this.requestDate = requestDate; }
    public void setPosition(int position) { this.position = position; }
    public void setStatus(WaitlistStatus status) { this.status = status; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}

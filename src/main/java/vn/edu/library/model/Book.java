package vn.edu.library.model;

import jakarta.persistence.*;
import org.hibernate.annotations.Nationalized;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "Books")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String bookId;

    @Column(nullable = false, length = 200)
    @Nationalized
    private String title;

    @Column(nullable = false, length = 100)
    @Nationalized
    private String author;

    @Column(unique = true, length = 20)
    private String isbn;

    @Column(length = 100)
    @Nationalized
    private String publisher;

    private Integer publishYear;

    @Column(nullable = false)
    private int quantity = 0;

    @Column(nullable = false)
    private int availableQuantity = 0;

    @Column(nullable = false)
    private double price = 0.0;

    @Column(length = 50)
    @Nationalized
    private String category;

    @Column(length = 50)
    @Nationalized
    private String location;

    @Column(length = 500)
    @Nationalized
    private String description;

    @Column(length = 255)
    private String coverImage;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookStatus status = BookStatus.AVAILABLE;

    @Column(updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDate lastInventoryDate;

    public enum BookStatus { AVAILABLE, UNAVAILABLE, DAMAGED, LOST }

    
    public Book() {}

    
    public Long getId() { return id; }
    public String getBookId() { return bookId; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getIsbn() { return isbn; }
    public String getPublisher() { return publisher; }
    public Integer getPublishYear() { return publishYear; }
    public int getQuantity() { return quantity; }
    public int getAvailableQuantity() { return availableQuantity; }
    public double getPrice() { return price; }
    public String getCategory() { return category; }
    public String getLocation() { return location; }
    public String getDescription() { return description; }
    public String getCoverImage() { return coverImage; }
    public BookStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDate getLastInventoryDate() { return lastInventoryDate; }

    
    public void setId(Long id) { this.id = id; }
    public void setBookId(String bookId) { this.bookId = bookId; }
    public void setTitle(String title) { this.title = title; }
    public void setAuthor(String author) { this.author = author; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public void setPublisher(String publisher) { this.publisher = publisher; }
    public void setPublishYear(Integer publishYear) { this.publishYear = publishYear; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setAvailableQuantity(int availableQuantity) { this.availableQuantity = availableQuantity; }
    public void setPrice(double price) { this.price = price; }
    public void setCategory(String category) { this.category = category; }
    public void setLocation(String location) { this.location = location; }
    public void setDescription(String description) { this.description = description; }
    public void setCoverImage(String coverImage) { this.coverImage = coverImage; }
    public void setStatus(BookStatus status) { this.status = status; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setLastInventoryDate(LocalDate lastInventoryDate) { this.lastInventoryDate = lastInventoryDate; }

    
    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id;
        private String bookId, title, author, isbn, publisher, category, location, description, coverImage;
        private Integer publishYear;
        private int quantity = 0, availableQuantity = 0;
        private double price = 0.0;
        private BookStatus status = BookStatus.AVAILABLE;
        private LocalDateTime createdAt = LocalDateTime.now();
        private LocalDate lastInventoryDate;

        public Builder id(Long v) { this.id = v; return this; }
        public Builder bookId(String v) { this.bookId = v; return this; }
        public Builder title(String v) { this.title = v; return this; }
        public Builder author(String v) { this.author = v; return this; }
        public Builder isbn(String v) { this.isbn = v; return this; }
        public Builder publisher(String v) { this.publisher = v; return this; }
        public Builder publishYear(Integer v) { this.publishYear = v; return this; }
        public Builder quantity(int v) { this.quantity = v; return this; }
        public Builder availableQuantity(int v) { this.availableQuantity = v; return this; }
        public Builder price(double v) { this.price = v; return this; }
        public Builder category(String v) { this.category = v; return this; }
        public Builder location(String v) { this.location = v; return this; }
        public Builder description(String v) { this.description = v; return this; }
        public Builder coverImage(String v) { this.coverImage = v; return this; }
        public Builder status(BookStatus v) { this.status = v; return this; }
        public Builder createdAt(LocalDateTime v) { this.createdAt = v; return this; }
        public Builder lastInventoryDate(LocalDate v) { this.lastInventoryDate = v; return this; }

        public Book build() {
            Book b = new Book();
            b.id = id; b.bookId = bookId; b.title = title; b.author = author;
            b.isbn = isbn; b.publisher = publisher; b.publishYear = publishYear;
            b.quantity = quantity; b.availableQuantity = availableQuantity; b.price = price;
            b.category = category; b.location = location; b.description = description;
            b.coverImage = coverImage; b.status = status; b.createdAt = createdAt;
            b.lastInventoryDate = lastInventoryDate;
            return b;
        }
    }

    @Override
    public String toString() {
        return "Book{id=" + id + ", bookId='" + bookId + "', title='" + title + "'}";
    }
}

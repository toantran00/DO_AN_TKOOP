package vn.edu.library.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "InventoryRecords")
public class Inventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String inventoryId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private InventorySession session;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CheckStatus checkStatus = CheckStatus.FOUND;

    @Column(length = 50)
    private String location;

    @Column(length = 50)
    private String newLocation;

    @Column(length = 500)
    private String damageNotes;

    @Enumerated(EnumType.STRING)
    private DiscrepancyType discrepancyType = DiscrepancyType.NONE;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "checked_by")
    private User checkedBy;

    @Column(updatable = false)
    private LocalDateTime checkedAt = LocalDateTime.now();

    public enum CheckStatus { FOUND, NOT_FOUND, DAMAGED, LOCATION_CHANGED }
    public enum DiscrepancyType { NONE, MISSING, DAMAGED, MISPLACED, EXTRA }

    
    public Inventory() {}

    
    public Long getId() { return id; }
    public String getInventoryId() { return inventoryId; }
    public InventorySession getSession() { return session; }
    public Book getBook() { return book; }
    public CheckStatus getCheckStatus() { return checkStatus; }
    public String getLocation() { return location; }
    public String getNewLocation() { return newLocation; }
    public String getDamageNotes() { return damageNotes; }
    public DiscrepancyType getDiscrepancyType() { return discrepancyType; }
    public User getCheckedBy() { return checkedBy; }
    public LocalDateTime getCheckedAt() { return checkedAt; }

    
    public void setId(Long id) { this.id = id; }
    public void setInventoryId(String inventoryId) { this.inventoryId = inventoryId; }
    public void setSession(InventorySession session) { this.session = session; }
    public void setBook(Book book) { this.book = book; }
    public void setCheckStatus(CheckStatus checkStatus) { this.checkStatus = checkStatus; }
    public void setLocation(String location) { this.location = location; }
    public void setNewLocation(String newLocation) { this.newLocation = newLocation; }
    public void setDamageNotes(String damageNotes) { this.damageNotes = damageNotes; }
    public void setDiscrepancyType(DiscrepancyType discrepancyType) { this.discrepancyType = discrepancyType; }
    public void setCheckedBy(User checkedBy) { this.checkedBy = checkedBy; }
    public void setCheckedAt(LocalDateTime checkedAt) { this.checkedAt = checkedAt; }

    
    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id;
        private String inventoryId, location, newLocation, damageNotes;
        private InventorySession session;
        private Book book;
        private CheckStatus checkStatus = CheckStatus.FOUND;
        private DiscrepancyType discrepancyType = DiscrepancyType.NONE;
        private User checkedBy;
        private LocalDateTime checkedAt = LocalDateTime.now();

        public Builder id(Long v) { this.id = v; return this; }
        public Builder inventoryId(String v) { this.inventoryId = v; return this; }
        public Builder session(InventorySession v) { this.session = v; return this; }
        public Builder book(Book v) { this.book = v; return this; }
        public Builder checkStatus(CheckStatus v) { this.checkStatus = v; return this; }
        public Builder location(String v) { this.location = v; return this; }
        public Builder newLocation(String v) { this.newLocation = v; return this; }
        public Builder damageNotes(String v) { this.damageNotes = v; return this; }
        public Builder discrepancyType(DiscrepancyType v) { this.discrepancyType = v; return this; }
        public Builder checkedBy(User v) { this.checkedBy = v; return this; }
        public Builder checkedAt(LocalDateTime v) { this.checkedAt = v; return this; }

        public Inventory build() {
            Inventory inv = new Inventory();
            inv.id = id; inv.inventoryId = inventoryId; inv.session = session;
            inv.book = book; inv.checkStatus = checkStatus; inv.location = location;
            inv.newLocation = newLocation; inv.damageNotes = damageNotes;
            inv.discrepancyType = discrepancyType; inv.checkedBy = checkedBy; inv.checkedAt = checkedAt;
            return inv;
        }
    }
}

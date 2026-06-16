package vn.edu.library.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "InventorySessions")
public class InventorySession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String sessionId;

    @Column(nullable = false, length = 200)
    private String sessionName;

    @Column(nullable = false)
    private LocalDate startDate = LocalDate.now();

    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SessionStatus status = SessionStatus.IN_PROGRESS;

    @Column(nullable = false)
    private boolean isDraft = true;

    @Column(length = 1000)
    private String notes;

    @Column(nullable = false)
    private int totalBooksChecked = 0;

    @Column(nullable = false)
    private int discrepancyCount = 0;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @Column(updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public enum SessionStatus { IN_PROGRESS, COMPLETED, DRAFT }

    
    public InventorySession() {}

    
    public Long getId() { return id; }
    public String getSessionId() { return sessionId; }
    public String getSessionName() { return sessionName; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public SessionStatus getStatus() { return status; }
    public boolean isDraft() { return isDraft; }
    public String getNotes() { return notes; }
    public int getTotalBooksChecked() { return totalBooksChecked; }
    public int getDiscrepancyCount() { return discrepancyCount; }
    public User getCreatedBy() { return createdBy; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    
    public void setId(Long id) { this.id = id; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
    public void setSessionName(String sessionName) { this.sessionName = sessionName; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public void setStatus(SessionStatus status) { this.status = status; }
    public void setDraft(boolean isDraft) { this.isDraft = isDraft; }
    public void setNotes(String notes) { this.notes = notes; }
    public void setTotalBooksChecked(int totalBooksChecked) { this.totalBooksChecked = totalBooksChecked; }
    public void setDiscrepancyCount(int discrepancyCount) { this.discrepancyCount = discrepancyCount; }
    public void setCreatedBy(User createdBy) { this.createdBy = createdBy; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    
    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id;
        private String sessionId, sessionName, notes;
        private LocalDate startDate = LocalDate.now(), endDate;
        private SessionStatus status = SessionStatus.IN_PROGRESS;
        private boolean isDraft = true;
        private int totalBooksChecked = 0, discrepancyCount = 0;
        private User createdBy;
        private LocalDateTime createdAt = LocalDateTime.now();

        public Builder id(Long v) { this.id = v; return this; }
        public Builder sessionId(String v) { this.sessionId = v; return this; }
        public Builder sessionName(String v) { this.sessionName = v; return this; }
        public Builder startDate(LocalDate v) { this.startDate = v; return this; }
        public Builder endDate(LocalDate v) { this.endDate = v; return this; }
        public Builder status(SessionStatus v) { this.status = v; return this; }
        public Builder isDraft(boolean v) { this.isDraft = v; return this; }
        public Builder notes(String v) { this.notes = v; return this; }
        public Builder totalBooksChecked(int v) { this.totalBooksChecked = v; return this; }
        public Builder discrepancyCount(int v) { this.discrepancyCount = v; return this; }
        public Builder createdBy(User v) { this.createdBy = v; return this; }
        public Builder createdAt(LocalDateTime v) { this.createdAt = v; return this; }

        public InventorySession build() {
            InventorySession s = new InventorySession();
            s.id = id; s.sessionId = sessionId; s.sessionName = sessionName;
            s.startDate = startDate; s.endDate = endDate; s.status = status;
            s.isDraft = isDraft; s.notes = notes;
            s.totalBooksChecked = totalBooksChecked; s.discrepancyCount = discrepancyCount;
            s.createdBy = createdBy; s.createdAt = createdAt;
            return s;
        }
    }
}

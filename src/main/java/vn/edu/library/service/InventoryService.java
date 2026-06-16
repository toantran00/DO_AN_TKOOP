package vn.edu.library.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.library.model.*;
import vn.edu.library.repository.*;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;
import java.util.stream.Collectors;

@Service
@Transactional
public class InventoryService {

    private final InventorySessionRepository sessionRepository;
    private final InventoryRepository inventoryRepository;
    private final BookRepository bookRepository;

    public InventoryService(InventorySessionRepository sessionRepository,
                             InventoryRepository inventoryRepository,
                             BookRepository bookRepository) {
        this.sessionRepository = sessionRepository;
        this.inventoryRepository = inventoryRepository;
        this.bookRepository = bookRepository;
    }

    public List<InventorySession> getAllSessions() {
        return sessionRepository.findByOrderByCreatedAtDesc();
    }

    public Optional<InventorySession> getSessionById(Long id) {
        return sessionRepository.findById(id);
    }

    public InventorySession createSession(String sessionName, String notes, User createdBy) {
        long count = sessionRepository.count();
        InventorySession session = InventorySession.builder()
                .sessionId(String.format("KK%04d", count + 1))
                .sessionName(sessionName)
                .startDate(LocalDate.now())
                .status(InventorySession.SessionStatus.IN_PROGRESS)
                .isDraft(true)
                .notes(notes)
                .totalBooksChecked(0)
                .discrepancyCount(0)
                .createdBy(createdBy)
                .build();
        return sessionRepository.save(session);
    }

    public InventorySession completeSession(Long sessionId) {
        return confirmCompletion(sessionId, false);
    }

    
    public InventorySession confirmCompletion(Long sessionId, boolean isDraft) {
        if (isDraft) {
            return saveTemporaryStatus(sessionId);
        }
        InventorySession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy phiên kiểm kho"));

        
        List<Book> unscannedBooks = getUnscannedBooks(sessionId);
        long count = inventoryRepository.count();
        for (Book book : unscannedBooks) {
            Inventory missingRecord = Inventory.builder()
                    .inventoryId(String.format("KK%06d", ++count))
                    .session(session)
                    .book(book)
                    .checkStatus(Inventory.CheckStatus.NOT_FOUND)
                    .location(book.getLocation())
                    .discrepancyType(Inventory.DiscrepancyType.MISSING)
                    .damageNotes("Sách chưa được quét khi hoàn tất phiên kiểm kê")
                    .build();
            updateStatus(missingRecord, Inventory.CheckStatus.NOT_FOUND);
            recordDiscrepancy(missingRecord, Inventory.DiscrepancyType.MISSING);
            inventoryRepository.save(missingRecord);
            updateStatus(book, Book.BookStatus.LOST);
            book.setLastInventoryDate(LocalDate.now());
            updateInventory(book);
        }

        
        refreshSessionCounters(session);

        
        for (Inventory record : inventoryRepository.findBySession(session)) {
            Book b = record.getBook();
            b.setLastInventoryDate(LocalDate.now());
            updateInventory(b);
        }

        session.setStatus(InventorySession.SessionStatus.COMPLETED);
        session.setEndDate(LocalDate.now());
        session.setDraft(false);
        return sessionRepository.save(session);
    }

    public InventorySession saveDraft(Long sessionId) {
        return saveTemporaryStatus(sessionId);
    }

    
    public InventorySession saveTemporaryStatus(Long sessionId) {
        InventorySession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy phiên kiểm kho"));
        session.setStatus(InventorySession.SessionStatus.DRAFT);
        session.setDraft(true);
        return sessionRepository.save(session);
    }

    public Inventory checkBook(Long sessionId, Long bookId, Inventory.CheckStatus checkStatus,
                                String location, String damageNotes, User checkedBy) {
        InventorySession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy phiên kiểm kho"));
        if (session.getStatus() == InventorySession.SessionStatus.COMPLETED) {
            throw new RuntimeException("Phiên kiểm kho đã hoàn tất");
        }

        
        if (session.getStatus() == InventorySession.SessionStatus.DRAFT) {
            session.setStatus(InventorySession.SessionStatus.IN_PROGRESS);
        }

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sách"));

        String originalLocation = book.getLocation();
        String actualLocation = location == null ? "" : location.trim();
        boolean isInSessionArea = checkLocation(sessionId, bookId);
        boolean isSameAsDbLocation = checkLocation(bookId, actualLocation);
        boolean isCorrectLocation = isInSessionArea && isSameAsDbLocation;

        
        Optional<Inventory> existing = inventoryRepository.findBySessionAndBook(session, book);

        long count = inventoryRepository.count();
        Inventory record;
        if (existing.isPresent()) {
            record = existing.get();
            record.setLocation(originalLocation);
        } else {
            record = Inventory.builder()
                    .inventoryId(String.format("KK%06d", count + 1))
                    .session(session)
                    .book(book)
                    .location(originalLocation)
                    .checkedBy(checkedBy)
                    .build();
        }

        
        Inventory.CheckStatus effectiveStatus = checkStatus;
        Inventory.DiscrepancyType discrepancyType = Inventory.DiscrepancyType.NONE;

        if (!isCorrectLocation) {
            effectiveStatus = Inventory.CheckStatus.LOCATION_CHANGED;
        }

        switch (effectiveStatus) {
            case FOUND:
                recordDiscrepancy(record, Inventory.DiscrepancyType.NONE);
                break;
            case LOCATION_CHANGED:
                discrepancyType = Inventory.DiscrepancyType.MISPLACED;
                String targetLocation = actualLocation.isBlank() ? session.getNotes() : actualLocation;
                updateNewLocation(record, book, targetLocation);
                recordDiscrepancy(record, Inventory.DiscrepancyType.MISPLACED);
                break;
            case DAMAGED:
                discrepancyType = Inventory.DiscrepancyType.DAMAGED;
                saveDamageStatus(record, damageNotes, book);
                recordDiscrepancy(record, Inventory.DiscrepancyType.DAMAGED);
                break;
            case NOT_FOUND:
                discrepancyType = Inventory.DiscrepancyType.MISSING;
                recordDiscrepancy(record, Inventory.DiscrepancyType.MISSING);
                break;
            default:
                break;
        }

        updateStatus(record, effectiveStatus);
        if (record.getDiscrepancyType() == null) {
            recordDiscrepancy(record, discrepancyType);
        }
        if (effectiveStatus != Inventory.CheckStatus.DAMAGED) {
            record.setDamageNotes(null);
        }
        record.setCheckedBy(checkedBy);

        inventoryRepository.save(record);

        book.setLastInventoryDate(LocalDate.now());
        updateInventory(book);

        updateInventoryLog(session);

        return record;
    }

    
    public Inventory checkBook(Long sessionId, Long bookId, Inventory.CheckStatus checkStatus) {
        return checkBook(sessionId, bookId, checkStatus, null, null, null);
    }

    
    public Inventory checkBook(Long bookId, Inventory.CheckStatus checkStatus) {
        InventorySession session = getLatestSessionOrThrow();
        return checkBook(session.getId(), bookId, checkStatus, null, null, null);
    }

    
    public boolean checkLocation(Long sessionId, Long bookId) {
        InventorySession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy phiên kiểm kho"));
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sách"));
        return belongsToSessionArea(session, book);
    }

    
    public boolean checkLocation(Long bookId) {
        return checkLocation(bookId, (String) null);
    }

    
    public boolean checkLocation(Long bookId, String actualLocation) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sách"));
        String originalLocation = book.getLocation();
        String normalizedActual = actualLocation == null ? "" : actualLocation.trim();
        boolean hasActualLocation = !normalizedActual.isBlank();
        return !hasActualLocation || (originalLocation != null
                && originalLocation.trim().equalsIgnoreCase(normalizedActual));
    }

    
    public void updateStatus(Inventory record, Inventory.CheckStatus status) {
        record.setCheckStatus(status);
    }

    
    public void updateStatus(Book book, Book.BookStatus status) {
        book.setStatus(status);
    }

    
    public void saveDamageStatus(Inventory record, String notes, Book book) {
        record.setDamageNotes(notes);
        updateStatus(book, Book.BookStatus.DAMAGED);
    }

    
    public void saveDamageStatus(String notes) {
        InventorySession session = getLatestSessionOrThrow();
        Inventory record = getLatestRecordOrThrow(session);
        saveDamageStatus(record, notes, record.getBook());
        inventoryRepository.save(record);
        updateInventory(record.getBook());
    }

    
    public void updateNewLocation(Inventory record, Book book, String actualLocation) {
        String normalizedActual = actualLocation == null ? "" : actualLocation.trim();
        record.setNewLocation(normalizedActual);
        if (!normalizedActual.isBlank()) {
            book.setLocation(normalizedActual);
        }
    }

    
    public void updateNewLocation() {
        InventorySession session = getLatestSessionOrThrow();
        Inventory record = getLatestRecordOrThrow(session);
        updateNewLocation(record, record.getBook(), session.getNotes());
        inventoryRepository.save(record);
        updateInventory(record.getBook());
    }

    
    public void recordDiscrepancy(Inventory record, Inventory.DiscrepancyType discrepancyType) {
        record.setDiscrepancyType(discrepancyType);
    }

    
    public void recordDiscrepancy(String type) {
        InventorySession session = getLatestSessionOrThrow();
        Inventory record = getLatestRecordOrThrow(session);
        Inventory.DiscrepancyType discrepancyType;
        try {
            discrepancyType = Inventory.DiscrepancyType.valueOf(type == null ? "NONE" : type.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            discrepancyType = Inventory.DiscrepancyType.NONE;
        }
        recordDiscrepancy(record, discrepancyType);
        inventoryRepository.save(record);
    }

    
    public Book updateInventory(Book book) {
        return bookRepository.save(book);
    }

    
    public Book updateInventory() {
        InventorySession session = getLatestSessionOrThrow();
        Inventory record = getLatestRecordOrThrow(session);
        return updateInventory(record.getBook());
    }

    
    public InventorySession updateInventoryLog(InventorySession session) {
        refreshSessionCounters(session);
        return sessionRepository.save(session);
    }

    
    public InventorySession updateInventoryLog() {
        return updateInventoryLog(getLatestSessionOrThrow());
    }

    
    public String alert(String message) {
        return message;
    }

    public List<Book> getAllBooksForInventory() {
        return bookRepository.findAll();
    }

    public List<String> getAvailableShelves() {
        return bookRepository.findDistinctNonEmptyLocations().stream()
                .map(this::extractShelfToken)
                .flatMap(token -> token.isBlank() ? Stream.empty() : Stream.of(token))
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    public List<Book> getExpectedBooksForSession(Long sessionId) {
        InventorySession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy phiên kiểm kho"));
        return bookRepository.findAll().stream()
                .filter(book -> belongsToSessionArea(session, book))
                .collect(Collectors.toList());
    }

    public List<Inventory> getRecordsBySession(Long sessionId) {
        InventorySession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy phiên kiểm kho"));
        return inventoryRepository.findBySession(session);
    }

    public List<Book> getUnscannedBooks(Long sessionId) {
        List<Book> allBooks = getExpectedBooksForSession(sessionId);
        List<Book> checkedBooks = inventoryRepository.findCheckedBooksBySession(sessionId);
        Set<Long> checkedIds = new HashSet<>();
        for (Book checked : checkedBooks) {
            checkedIds.add(checked.getId());
        }
        return allBooks.stream()
                .filter(book -> !checkedIds.contains(book.getId()))
                .toList();
    }

    
    public List<Book> getUnscannedBooks() {
        return getUnscannedBooks(getLatestSessionOrThrow().getId());
    }

    
    public InventorySession confirmCompletion(boolean isDraft) {
        return confirmCompletion(getLatestSessionOrThrow().getId(), isDraft);
    }

    
    public InventorySession saveTemporaryStatus() {
        return saveTemporaryStatus(getLatestSessionOrThrow().getId());
    }

    private InventorySession getLatestSessionOrThrow() {
        return sessionRepository.findByOrderByCreatedAtDesc().stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Không có phiên kiểm kho để thao tác"));
    }

    private Inventory getLatestRecordOrThrow(InventorySession session) {
        List<Inventory> records = inventoryRepository.findBySession(session);
        if (records.isEmpty()) {
            throw new RuntimeException("Không có bản ghi kiểm kê để thao tác");
        }
        return records.get(records.size() - 1);
    }

    private void refreshSessionCounters(InventorySession session) {
        List<Inventory> records = inventoryRepository.findBySession(session);
        session.setTotalBooksChecked(records.size());
        int discrepancyCount = (int) records.stream()
                .filter(r -> r.getDiscrepancyType() != Inventory.DiscrepancyType.NONE)
                .count();
        session.setDiscrepancyCount(discrepancyCount);
    }

    private boolean belongsToSessionArea(InventorySession session, Book book) {
        String areaToken = normalizeAreaToken(session.getNotes());
        if (areaToken.isBlank()) {
            return true;
        }
        String location = book.getLocation();
        if (location == null || location.isBlank()) {
            return false;
        }
        String normalizedLocation = location.toUpperCase().replace(" ", "");
        return normalizedLocation.startsWith(areaToken + "-")
                || normalizedLocation.equals(areaToken);
    }

    private String normalizeAreaToken(String rawArea) {
        if (rawArea == null) {
            return "";
        }
        return rawArea.toUpperCase()
                .replace("KHU VỰC", "")
                .replace("KHU VUC", "")
                .replace("KỆ", "")
                .replace("KE", "")
                .replace(":", "")
                .trim()
                .replace(" ", "");
    }

    private String extractShelfToken(String location) {
        String normalized = normalizeAreaToken(location);
        int dashIndex = normalized.indexOf('-');
        if (dashIndex > 0) {
            return normalized.substring(0, dashIndex);
        }
        return normalized;
    }
}

package vn.edu.library.service;

import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.library.model.*;
import vn.edu.library.repository.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class PenaltyService {

    private static final double OVERDUE_RATE = 2000.0;
    private static final double LOCK_DEBT_THRESHOLD = 500000.0;

    private final PenaltyRepository penaltyRepository;
    private final BorrowTicketRepository borrowTicketRepository;
    private final BookRepository bookRepository;
    private final ReaderRepository readerRepository;

    public PenaltyService(PenaltyRepository penaltyRepository,
                          BorrowTicketRepository borrowTicketRepository,
                          BookRepository bookRepository,
                          ReaderRepository readerRepository) {
        this.penaltyRepository = penaltyRepository;
        this.borrowTicketRepository = borrowTicketRepository;
        this.bookRepository = bookRepository;
        this.readerRepository = readerRepository;
    }

    public Page<Penalty> getAllPenalties(int page, int size) {
        return penaltyRepository.findAll(PageRequest.of(page, size, Sort.by("createdAt").descending()));
    }

    public Page<Penalty> searchPenalties(String keyword, int page, int size) {
        return penaltyRepository.searchPenalties(keyword, PageRequest.of(page, size));
    }

    public Optional<Penalty> getById(Long id) {
        return penaltyRepository.findById(id);
    }

    public List<Penalty> getPenaltiesByReader(Reader reader) {
        return penaltyRepository.findByReader(reader);
    }

    public List<Penalty> getUnpaidPenaltiesByReader(Reader reader) {
        return penaltyRepository.findByReaderAndStatus(reader, Penalty.PenaltyStatus.UNPAID);
    }

    public FineCalculationResult calculateFine(Long borrowTicketId, Penalty.DamageLevel damageLevel) {
        BorrowTicket ticket = borrowTicketRepository.findById(borrowTicketId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy phiếu mượn"));

        Penalty.DamageLevel level = damageLevel != null ? damageLevel : Penalty.DamageLevel.NONE;
        int overdueDays = ticket.calculateOverdueDays();
        double overdueFine = overdueDays * OVERDUE_RATE;

        double compensationFee = 0.0;
        if (level != Penalty.DamageLevel.NONE) {
            double bookValue = getBookValue(ticket.getBook().getId());
            compensationFee = calculateCompensation(bookValue, level);
        }

        double totalFine = overdueFine + compensationFee;
        String violationInfo = overdueDays > 0
                ? "Quá hạn " + overdueDays + " ngày"
                : "Không quá hạn";

        return new FineCalculationResult(ticket, level, overdueDays, OVERDUE_RATE, overdueFine,
                compensationFee, totalFine, violationInfo);
    }

    
    public int calculateOverdueDays(Long borrowTicketId) {
        BorrowTicket ticket = borrowTicketRepository.findById(borrowTicketId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy phiếu mượn"));
        return ticket.calculateOverdueDays();
    }

    
    public int calculateOverdueDays() {
        BorrowTicket ticket = getLatestBorrowTicketOrThrow();
        return ticket.calculateOverdueDays();
    }

    


    public Penalty createPenalty(Long borrowTicketId, Penalty.DamageLevel damageLevel, String reason) {
        FineCalculationResult calc = calculateFine(borrowTicketId, damageLevel);
        return createPenaltyRecord(calc, reason);
    }

    public ReturnProcessingResult confirmReturn(Long borrowTicketId,
                                                Penalty.DamageLevel damageLevel,
                                                String reason) {
        BorrowTicket ticket = borrowTicketRepository.findById(borrowTicketId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy phiếu mượn"));

        if (ticket.getStatus() == BorrowTicket.BorrowStatus.RETURNED) {
            throw new RuntimeException("Phiếu mượn này đã được xử lý trả sách trước đó.");
        }

        FineCalculationResult calc = calculateFine(borrowTicketId, damageLevel);
        ticket.setReturnDate(LocalDate.now());

        Book book = ticket.getBook();
        if (calc.getDamageLevel() == Penalty.DamageLevel.LOST) {
            book.setStatus(Book.BookStatus.LOST);
            ticket.setStatus(BorrowTicket.BorrowStatus.LOST);
        } else {
            ticket.setStatus(BorrowTicket.BorrowStatus.RETURNED);
            book.setAvailableQuantity(book.getAvailableQuantity() + 1);
            if (book.getAvailableQuantity() > 0) {
                book.setStatus(Book.BookStatus.AVAILABLE);
            }
            if (calc.getDamageLevel() == Penalty.DamageLevel.HEAVY) {
                book.setStatus(Book.BookStatus.DAMAGED);
            }
        }
        borrowTicketRepository.save(ticket);
        bookRepository.save(book);

        Penalty savedPenalty = null;
        boolean debtUpdated = false;
        if (calc.getTotalFine() > 0) {
            if (penaltyRepository.existsByBorrowTicket_Id(ticket.getId())) {
                throw new RuntimeException(alert("Phiếu mượn này đã có biên bản phạt."));
            }
            savedPenalty = saveToDB(calc, reason);
            debtUpdated = true;
        }

        Reader reader = ticket.getReader();
        double currentDebt = getCurrentDebt(reader.getId());
        boolean locked = false;
        if (debtUpdated && currentDebt > LOCK_DEBT_THRESHOLD) {
            lockCard(reader.getId());
            locked = true;
            currentDebt = getCurrentDebt(reader.getId());
        }

        return new ReturnProcessingResult(savedPenalty, currentDebt, locked, calc);
    }

    
    public double confirmReturn(Long readerId, double totalFine) {
        updateDebt(readerId, totalFine);
        double totalDebt = getCurrentDebt(readerId);
        if (totalDebt > LOCK_DEBT_THRESHOLD) {
            lockCard(readerId);
        }
        return totalDebt;
    }

    public void confirmPayment(Long penaltyId) {
        Penalty penalty = penaltyRepository.findById(penaltyId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy phiếu phạt"));
        penalty.setStatus(Penalty.PenaltyStatus.PAID);
        penaltyRepository.save(penalty);

        
        Reader reader = penalty.getReader();
        double newDebt = Math.max(0, reader.getDebt() - penalty.getTotalFine());
        reader.setDebt(newDebt);

        
        if (reader.getCardStatus() == Reader.CardStatus.LOCKED
                && newDebt <= 0) {
            reader.setCardStatus(Reader.CardStatus.ACTIVE);
        }

        readerRepository.save(reader);
    }

    public double getTotalUnpaidByReader(Long readerId) {
        Double total = penaltyRepository.sumUnpaidFinesByReader(readerId);
        return total != null ? total : 0.0;
    }

    public long countUnpaid() {
        return penaltyRepository.findByStatus(Penalty.PenaltyStatus.UNPAID).size();
    }

    
    public double getBookValue(Long bookId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sách"));
        return book.getPrice();
    }

    
    public double calculateCompensation(double bookValue, Penalty.DamageLevel level) {
        Penalty tempPenalty = new Penalty();
        return tempPenalty.calculateCompensation(bookValue, level);
    }

    
    public Penalty saveToDB(FineCalculationResult calc, String reason) {
        return createPenaltyRecord(calc, reason);
    }

    
    public void saveToDB() {
        throw new RuntimeException("Thiếu dữ liệu để lưu phiếu phạt. Vui lòng dùng saveToDB(calc, reason).");
    }

    
    public void updateDebt(Long readerId, double amount) {
        Reader reader = readerRepository.findById(readerId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy độc giả"));
        reader.setDebt(reader.getDebt() + amount);
        readerRepository.save(reader);
    }

    
    public void updateDebt(double totalFine) {
        Reader reader = getReaderFromLatestPenaltyOrThrow();
        updateDebt(reader.getId(), totalFine);
    }

    
    public double getCurrentDebt(Long readerId) {
        Reader reader = readerRepository.findById(readerId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy độc giả"));
        return reader.getDebt();
    }

    
    public double getCurrentDebt() {
        Reader reader = getReaderFromLatestPenaltyOrThrow();
        return getCurrentDebt(reader.getId());
    }

    
    public void lockCard(Long readerId) {
        Reader reader = readerRepository.findById(readerId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy độc giả"));
        reader.setCardStatus(Reader.CardStatus.LOCKED);
        readerRepository.save(reader);
    }

    
    public void lockCard() {
        Reader reader = getReaderFromLatestPenaltyOrThrow();
        lockCard(reader.getId());
    }

    
    public String alert(String message) {
        return message;
    }

    private Penalty createPenaltyRecord(FineCalculationResult calc, String reason) {
        BorrowTicket ticket = calc.getTicket();
        long count = penaltyRepository.count();
        Penalty penalty = Penalty.builder()
                .penaltyId(String.format("PH%06d", count + 1))
                .borrowTicket(ticket)
                .reader(ticket.getReader())
                .book(ticket.getBook())
                .overdueDays(calc.getOverdueDays())
                .overdueRate(calc.getOverdueRate())
                .overdueFine(calc.getOverdueFine())
                .damageLevel(calc.getDamageLevel())
                .compensationFee(calc.getCompensationFee())
                .totalFine(calc.getTotalFine())
                .status(Penalty.PenaltyStatus.UNPAID)
                .reason(reason)
                .penaltyDate(LocalDate.now())
                .build();
        penalty = penaltyRepository.save(penalty);

        double totalDebt = confirmReturn(ticket.getReader().getId(), calc.getTotalFine());
        if (totalDebt > LOCK_DEBT_THRESHOLD) {
            lockCard(ticket.getReader().getId());
        }
        return penalty;
    }

    private BorrowTicket getLatestBorrowTicketOrThrow() {
        return borrowTicketRepository.findAll(PageRequest.of(0, 1, Sort.by("createdAt").descending()))
                .getContent().stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Không có phiếu mượn để thao tác"));
    }

    private Reader getReaderFromLatestPenaltyOrThrow() {
        Penalty latestPenalty = penaltyRepository.findAll(PageRequest.of(0, 1, Sort.by("createdAt").descending()))
                .getContent().stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Không có phiếu phạt để thao tác"));
        return latestPenalty.getReader();
    }

    public static class FineCalculationResult {
        private final BorrowTicket ticket;
        private final Penalty.DamageLevel damageLevel;
        private final int overdueDays;
        private final double overdueRate;
        private final double overdueFine;
        private final double compensationFee;
        private final double totalFine;
        private final String violationInfo;

        public FineCalculationResult(BorrowTicket ticket,
                                     Penalty.DamageLevel damageLevel,
                                     int overdueDays,
                                     double overdueRate,
                                     double overdueFine,
                                     double compensationFee,
                                     double totalFine,
                                     String violationInfo) {
            this.ticket = ticket;
            this.damageLevel = damageLevel;
            this.overdueDays = overdueDays;
            this.overdueRate = overdueRate;
            this.overdueFine = overdueFine;
            this.compensationFee = compensationFee;
            this.totalFine = totalFine;
            this.violationInfo = violationInfo;
        }

        public BorrowTicket getTicket() { return ticket; }
        public Penalty.DamageLevel getDamageLevel() { return damageLevel; }
        public int getOverdueDays() { return overdueDays; }
        public double getOverdueRate() { return overdueRate; }
        public double getOverdueFine() { return overdueFine; }
        public double getCompensationFee() { return compensationFee; }
        public double getTotalFine() { return totalFine; }
        public String getViolationInfo() { return violationInfo; }
    }

    public static class ReturnProcessingResult {
        private final Penalty penalty;
        private final double currentDebt;
        private final boolean cardLocked;
        private final FineCalculationResult fine;

        public ReturnProcessingResult(Penalty penalty,
                                      double currentDebt,
                                      boolean cardLocked,
                                      FineCalculationResult fine) {
            this.penalty = penalty;
            this.currentDebt = currentDebt;
            this.cardLocked = cardLocked;
            this.fine = fine;
        }

        public Penalty getPenalty() { return penalty; }
        public double getCurrentDebt() { return currentDebt; }
        public boolean isCardLocked() { return cardLocked; }
        public FineCalculationResult getFine() { return fine; }
    }
}

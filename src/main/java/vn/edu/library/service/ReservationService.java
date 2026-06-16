package vn.edu.library.service;

import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.library.model.*;
import vn.edu.library.repository.*;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ReservationService {

    private static final int MAX_ACTIVE_RESERVATIONS = 5;

    private static final List<Reservation.ReservationStatus> ACTIVE_STATUSES =
            Arrays.asList(Reservation.ReservationStatus.PENDING, Reservation.ReservationStatus.APPROVED);

    private final ReservationRepository reservationRepository;
    private final BookRepository bookRepository;
    private final ReaderRepository readerRepository;
    private final WaitlistRepository waitlistRepository;

    public ReservationService(ReservationRepository reservationRepository,
                               BookRepository bookRepository,
                               ReaderRepository readerRepository,
                               WaitlistRepository waitlistRepository) {
        this.reservationRepository = reservationRepository;
        this.bookRepository = bookRepository;
        this.readerRepository = readerRepository;
        this.waitlistRepository = waitlistRepository;
    }

    public Page<Reservation> getAllReservations(int page, int size) {
        return reservationRepository.findAllWithDetails(PageRequest.of(page, size));
    }

    public Page<Reservation> searchReservations(String keyword, int page, int size) {
        List<Reservation> all = reservationRepository.searchWithDetails(keyword);
        int start = page * size;
        int end = Math.min(start + size, all.size());
        List<Reservation> sub = start >= all.size() ? List.of() : all.subList(start, end);
        return new org.springframework.data.domain.PageImpl<>(sub, PageRequest.of(page, size), all.size());
    }

    public Optional<Reservation> getById(Long id) {
        return reservationRepository.findById(id);
    }

    public List<Reservation> getReservationsByReader(Reader reader) {
        return reservationRepository.findByReader(reader);
    }

    public long countActiveReservationsByReader(Long readerId) {
        return reservationRepository.countActiveReservationsByReader(readerId, ACTIVE_STATUSES);
    }

    public long countActiveReservationSlotsByReader(Long readerId) {
        long activeReservationCount = reservationRepository.countActiveReservationsByReader(readerId, ACTIVE_STATUSES);
        List<Waitlist.WaitlistStatus> activeWaitlistStatuses = Arrays.asList(
                Waitlist.WaitlistStatus.WAITING,
                Waitlist.WaitlistStatus.NOTIFIED
        );
        long activeWaitlistCount = waitlistRepository.countByReaderIdAndStatusIn(readerId, activeWaitlistStatuses);
        return Math.max(activeReservationCount, activeWaitlistCount);
    }

    public List<Reservation> getPendingReservations() {
        return reservationRepository.findByStatus(Reservation.ReservationStatus.PENDING);
    }

    public List<Reservation> getApprovedReservationsForBorrow() {
        return reservationRepository.findByStatusWithDetails(Reservation.ReservationStatus.APPROVED);
    }

    public Reservation getApprovedReservationForBorrow(Long reservationId, Long readerId, Long bookId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy yêu cầu đặt sách"));
        if (reservation.getStatus() != Reservation.ReservationStatus.APPROVED) {
            throw new RuntimeException("Yêu cầu đặt sách này chưa ở trạng thái đã duyệt.");
        }
        if (!reservation.getReader().getId().equals(readerId) || !reservation.getBook().getId().equals(bookId)) {
            throw new RuntimeException("Dữ liệu cho mượn từ yêu cầu đặt sách không hợp lệ.");
        }
        return reservation;
    }

    public Reservation completeReservationAfterBorrow(Long reservationId, String borrowTicketCode) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy yêu cầu đặt sách"));
        if (reservation.getStatus() != Reservation.ReservationStatus.APPROVED) {
            return reservation;
        }
        reservation.setStatus(Reservation.ReservationStatus.COMPLETED);
        reservation.setNotes("Đã cho mượn theo phiếu " + borrowTicketCode);
        closeActiveWaitlist(reservation.getReader().getId(), reservation.getBook().getId());
        return reservationRepository.save(reservation);
    }

    public Book requestBookReservation(Long bookId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sách"));

        int quantity = checkQuantity(book);
        if (quantity <= 0) {
            throw new RuntimeException("Sách hiện đã hết, không thể đặt giữ.");
        }
        return getBookInfo(book);
    }

    public Reservation confirmBookReservation(Long readerId, Long bookId) {
        Book book = requestBookReservation(bookId);
        Reader reader = readerRepository.findById(readerId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy độc giả"));

        if (!checkAccountStatus(reader)) {
            throw new RuntimeException("Thẻ độc giả đã bị khóa!");
        }

        if (!checkDuplication(readerId, bookId)) {
            throw new RuntimeException("Bạn đã đặt cuốn sách này rồi!");
        }

        if (!checkReservationLimit(readerId)) {
            throw new RuntimeException("Bạn đã đạt giới hạn số lượng sách đặt giữ!");
        }

        saveWaitlist(reader, book);

        long count = reservationRepository.count();
        Reservation reservation = Reservation.builder()
                .reservationId(String.format("DS%06d", count + 1))
                .reader(reader)
                .book(book)
                .reservationDate(LocalDate.now())
                .expiryDate(null)
                .status(Reservation.ReservationStatus.PENDING)
                .build();
        return save(reservation);
    }

    public Reservation confirmReservation(Long readerId, Long bookId) {
        return confirmBookReservation(readerId, bookId);
    }

    public Reservation requestReservation(Long readerId, Long bookId) {
        return confirmBookReservation(readerId, bookId);
    }

    public Reservation save(Reservation reservation) {
        return reservationRepository.save(reservation);
    }

    public Reservation save() {
        Reservation latestReservation = reservationRepository
                .findAll(PageRequest.of(0, 1, Sort.by("createdAt").descending()))
                .getContent()
                .stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Không có yêu cầu đặt sách để lưu"));
        return save(latestReservation);
    }

    public String displayMessage() {
        return "Đặt sách thành công!";
    }

    public boolean checkAccountStatus(Reader reader) {
        return reader.getCardStatus() == Reader.CardStatus.ACTIVE;
    }

    public boolean checkAccountStatus() {
        Reader reader = readerRepository
                .findAll(PageRequest.of(0, 1, Sort.by("createdAt").descending()))
                .getContent()
                .stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Không tìm thấy độc giả"));
        return checkAccountStatus(reader);
    }

    public boolean checkDuplication(Long readerId, Long bookId) {
        Optional<Reservation> existingReservation = reservationRepository
                .findActiveReservationByReaderAndBook(readerId, bookId, ACTIVE_STATUSES);

        if (existingReservation.isPresent()) {
            return false;
        }

        List<Waitlist.WaitlistStatus> activeWaitlistStatuses = Arrays.asList(
                Waitlist.WaitlistStatus.WAITING,
                Waitlist.WaitlistStatus.NOTIFIED
        );
        return !waitlistRepository.existsByReaderIdAndBookIdAndStatusIn(readerId, bookId, activeWaitlistStatuses);
    }

    public boolean checkReservationLimit(Long readerId) {
        return countActiveReservationSlotsByReader(readerId) < MAX_ACTIVE_RESERVATIONS;
    }

    public boolean checkReservationLimit() {
        Reader reader = readerRepository
                .findAll(PageRequest.of(0, 1, Sort.by("createdAt").descending()))
                .getContent()
                .stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Không tìm thấy độc giả"));
        return checkReservationLimit(reader.getId());
    }

    public int checkQuantity(Book book) {
        return book.getAvailableQuantity();
    }

    public Book getBookInfo(Book book) {
        return book;
    }

    private void saveWaitlist(Reader reader, Book book) {
        long count = waitlistRepository.count();
        int position = (int) waitlistRepository.countByBookIdAndStatusIn(
                book.getId(),
                Arrays.asList(Waitlist.WaitlistStatus.WAITING, Waitlist.WaitlistStatus.NOTIFIED)
        ) + 1;

        Waitlist waitlist = new Waitlist();
        waitlist.setWaitlistId(String.format("WL%06d", count + 1));
        waitlist.setReader(reader);
        waitlist.setBook(book);
        waitlist.setRequestDate(LocalDate.now());
        waitlist.setStatus(Waitlist.WaitlistStatus.WAITING);
        waitlist.setPosition(position);
        waitlistRepository.save(waitlist);
    }

    public Reservation approveReservation(Long id) {
        Reservation r = reservationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy yêu cầu"));
        r.setStatus(Reservation.ReservationStatus.APPROVED);
        r.setExpiryDate(LocalDate.now().plusDays(3));
        return reservationRepository.save(r);
    }

    public Reservation rejectReservation(Long id, String reason) {
        Reservation r = reservationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy yêu cầu"));
        r.setStatus(Reservation.ReservationStatus.REJECTED);
        if (reason != null && !reason.isBlank()) r.setNotes(reason);
        closeActiveWaitlist(r.getReader().getId(), r.getBook().getId());
        return reservationRepository.save(r);
    }

    public Reservation rejectReservation(Long id) {
        return rejectReservation(id, null);
    }

    public void cancelReservation(Long id) {
        Reservation r = reservationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy yêu cầu"));
        r.setStatus(Reservation.ReservationStatus.CANCELLED);
        closeActiveWaitlist(r.getReader().getId(), r.getBook().getId());
        reservationRepository.save(r);
    }

    public long countPending() {
        return reservationRepository.findByStatus(Reservation.ReservationStatus.PENDING).size();
    }

    private void closeActiveWaitlist(Long readerId, Long bookId) {
        List<Waitlist.WaitlistStatus> activeStatuses = Arrays.asList(
                Waitlist.WaitlistStatus.WAITING,
                Waitlist.WaitlistStatus.NOTIFIED
        );
        waitlistRepository.findFirstByReaderIdAndBookIdAndStatusInOrderByCreatedAtDesc(readerId, bookId, activeStatuses)
                .ifPresent(waitlist -> waitlist.setStatus(Waitlist.WaitlistStatus.CANCELLED));
    }
}
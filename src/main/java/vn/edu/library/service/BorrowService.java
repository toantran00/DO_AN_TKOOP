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
public class BorrowService {

    private final BorrowTicketRepository borrowTicketRepository;
    private final BookRepository bookRepository;
    private final ReaderRepository readerRepository;

    public BorrowService(BorrowTicketRepository borrowTicketRepository,
                         BookRepository bookRepository,
                         ReaderRepository readerRepository) {
        this.borrowTicketRepository = borrowTicketRepository;
        this.bookRepository = bookRepository;
        this.readerRepository = readerRepository;
    }

    public Page<BorrowTicket> getAllBorrowTickets(int page, int size) {
        return borrowTicketRepository.findAllWithDetails(PageRequest.of(page, size));
    }

    public Page<BorrowTicket> searchBorrowTickets(String keyword, int page, int size) {
        return borrowTicketRepository.searchBorrowTickets(keyword, PageRequest.of(page, size));
    }

    public Optional<BorrowTicket> getById(Long id) {
        return borrowTicketRepository.findById(id);
    }

    public List<BorrowTicket> getByReader(Reader reader) {
        return borrowTicketRepository.findByReader(reader);
    }

    public List<BorrowTicket> getByStatus(BorrowTicket.BorrowStatus status) {
        return borrowTicketRepository.findByStatus(status);
    }

    public BorrowTicket borrowBook(Long readerId, Long bookId, int borrowDays, Long librarianId) {
        Reader reader = readerRepository.findById(readerId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy độc giả"));
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sách"));

        if (reader.getCardStatus() != Reader.CardStatus.ACTIVE) {
            throw new RuntimeException("Thẻ độc giả đã bị khóa hoặc hết hạn!");
        }
        if (reader.getDebt() > 0) {
            throw new RuntimeException("Độc giả còn nợ phí chưa thanh toán!");
        }
        if (book.getAvailableQuantity() <= 0) {
            throw new RuntimeException("Sách không còn sẵn để mượn!");
        }
        long activeCount = borrowTicketRepository.countActiveBorrowsByReader(readerId);
        if (activeCount >= 5) {
            throw new RuntimeException("Độc giả đã mượn tối đa 5 cuốn!");
        }

        
        book.setAvailableQuantity(book.getAvailableQuantity() - 1);
        if (book.getAvailableQuantity() == 0) {
            book.setStatus(Book.BookStatus.UNAVAILABLE);
        }
        bookRepository.save(book);

        
        long count = borrowTicketRepository.count();
        BorrowTicket ticket = BorrowTicket.builder()
                .borrowTicketId(String.format("PM%06d", count + 1))
                .reader(reader)
                .book(book)
                .borrowDate(LocalDate.now())
                .dueDate(LocalDate.now().plusDays(borrowDays))
                .status(BorrowTicket.BorrowStatus.BORROWING)
                .build();
        return borrowTicketRepository.save(ticket);
    }

    public BorrowTicket returnBook(Long ticketId) {
        BorrowTicket ticket = borrowTicketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy phiếu mượn"));

        if (ticket.getStatus() == BorrowTicket.BorrowStatus.RETURNED) {
            throw new RuntimeException("Sách đã được trả rồi!");
        }

        ticket.setReturnDate(LocalDate.now());
        ticket.setStatus(BorrowTicket.BorrowStatus.RETURNED);

        
        Book book = ticket.getBook();
        book.setAvailableQuantity(book.getAvailableQuantity() + 1);
        book.setStatus(Book.BookStatus.AVAILABLE);
        bookRepository.save(book);

        return borrowTicketRepository.save(ticket);
    }

    public long countBorrowing() {
        return borrowTicketRepository.findByStatus(BorrowTicket.BorrowStatus.BORROWING).size();
    }

    public long countOverdue() {
        return borrowTicketRepository.findByStatus(BorrowTicket.BorrowStatus.OVERDUE).size();
    }
}

package vn.edu.library.service;

import org.springframework.data.domain.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.library.model.Book;
import vn.edu.library.model.BorrowTicket;
import vn.edu.library.model.Reservation;
import vn.edu.library.repository.BorrowTicketRepository;
import vn.edu.library.repository.BookRepository;
import vn.edu.library.repository.ReservationRepository;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class BookService {

    private final BookRepository bookRepository;
    private final BorrowTicketRepository borrowTicketRepository;
    private final ReservationRepository reservationRepository;

    public BookService(BookRepository bookRepository,
                       BorrowTicketRepository borrowTicketRepository,
                       ReservationRepository reservationRepository) {
        this.bookRepository = bookRepository;
        this.borrowTicketRepository = borrowTicketRepository;
        this.reservationRepository = reservationRepository;
    }

    public Page<Book> getAllBooks(int page, int size) {
        return bookRepository.findAll(PageRequest.of(page, size, Sort.by("createdAt").descending()));
    }

    public Page<Book> searchBooks(String keyword, int page, int size) {
        if (keyword == null || keyword.isBlank()) {
            return bookRepository.findAll(PageRequest.of(page, size));
        }
        return bookRepository.searchBooks(keyword, PageRequest.of(page, size));
    }

    public Page<Book> getAvailableBooks(int page, int size) {
        return bookRepository.findAvailableBooks(PageRequest.of(page, size));
    }

    public Optional<Book> getBookById(Long id) {
        return bookRepository.findById(id);
    }

    public Optional<Book> getBookByBookId(String bookId) {
        return bookRepository.findByBookId(bookId);
    }

    public Book saveBook(Book book) {
        return bookRepository.save(book);
    }

    public Book addBook(Book book) {
        return confirmAddBook(book);
    }

    
    public boolean validate(Book inputData) {
        if (inputData == null) return false;
        if (inputData.getTitle() == null || inputData.getTitle().trim().isEmpty()) return false;
        if (inputData.getAuthor() == null || inputData.getAuthor().trim().isEmpty()) return false;
        if (inputData.getQuantity() <= 0) return false;
        return inputData.getPrice() > 0;
    }

    
    public boolean checkISBN(String isbn) {
        return isbn != null && !isbn.isBlank() && existsByIsbn(isbn);
    }

    
    public String generateBookId() {
        long count = bookRepository.count();
        String candidateId;
        do {
            count++;
            candidateId = String.format("SACH%04d", count);
        } while (bookRepository.existsByBookId(candidateId));
        return candidateId;
    }

    
    public Book save(Book book) {
        return bookRepository.save(book);
    }

    
    public Book save() {
        Book latestBook = bookRepository
                .findAll(PageRequest.of(0, 1, Sort.by("createdAt").descending()))
                .getContent()
                .stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Không có sách để lưu"));
        return save(latestBook);
    }

    
    public Book confirmAddBook(Book inputData) {
        if (!validate(inputData)) {
            throw new RuntimeException("Vui lòng nhập đầy đủ và chính xác các thông tin bắt buộc!");
        }
        String isbn = inputData.getIsbn();
        if (checkISBN(isbn)) {
            throw new RuntimeException("Sách này đã tồn tại. Vui lòng thêm sách khác!");
        }
        if (inputData.getBookId() == null || inputData.getBookId().isBlank()) {
            inputData.setBookId(generateBookId());
        }
        inputData.setAvailableQuantity(inputData.getQuantity());
        return save(inputData);
    }

    
    public Book confirmAddBook(String title,
                               String author,
                               String isbn,
                               String publisher,
                               Integer publishYear,
                               int quantity,
                               double price) {
        Book inputData = new Book();
        inputData.setTitle(title);
        inputData.setAuthor(author);
        inputData.setIsbn(isbn);
        inputData.setPublisher(publisher);
        inputData.setPublishYear(publishYear);
        inputData.setQuantity(quantity);
        inputData.setPrice(price);
        return confirmAddBook(inputData);
    }

    public Book updateBook(Long id, Book updated) {
        return confirmBookUpdate(id, updated);
    }

    
    public Book requestBookUpdate(Long bookId) {
        Book oldData = getBookDetails(bookId);
        return displayForm(oldData);
    }

    
    public Book getBookDetails(Long bookId) {
        return bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sách"));
    }

    
    public Book displayForm(Book oldData) {
        return oldData;
    }

    
    public Book confirmBookUpdate(Long bookId, Book newData) {
        if (!validateData(newData)) {
            throw new RuntimeException(alert("Vui lòng nhập đầy đủ và chính xác các thông tin bắt buộc!"));
        }

        String newIsbn = newData.getIsbn();
        if (newIsbn != null) {
            newIsbn = newIsbn.trim();
            newData.setIsbn(newIsbn.isEmpty() ? null : newIsbn);
        }

        if (checkDuplicateISBN(newData.getIsbn(), bookId)) {
            throw new RuntimeException(alert("Cập nhật thất bại! Mã ISBN này đã thuộc về một cuốn sách khác."));
        }

        return updateInformation(bookId, newData);
    }

    
    public boolean validateData(Book newData) {
        if (newData == null) return false;
        if (newData.getTitle() == null || newData.getTitle().trim().isEmpty()) return false;
        if (newData.getAuthor() == null || newData.getAuthor().trim().isEmpty()) return false;

        String isbn = newData.getIsbn();
        if (isbn != null && !isbn.isBlank() && !isbn.trim().matches("^[\\d\\-X]{5,20}$")) return false;

        Integer publishYear = newData.getPublishYear();
        if (publishYear != null && (publishYear < 1900 || publishYear > 2030)) return false;
        if (newData.getQuantity() <= 0) return false;
        return newData.getPrice() > 0;
    }

    
    public boolean checkDuplicateISBN(String newIsbn, Long bookId) {
        return newIsbn != null && !newIsbn.isBlank() && bookRepository.existsByIsbnAndIdNot(newIsbn, bookId);
    }

    
    public Book updateInformation(Long bookId, Book newData) {
        Book oldData = getBookDetails(bookId);
        int diff = newData.getQuantity() - oldData.getQuantity();

        oldData.setTitle(newData.getTitle());
        oldData.setAuthor(newData.getAuthor());
        oldData.setIsbn(newData.getIsbn());
        oldData.setPublisher(newData.getPublisher());
        oldData.setPublishYear(newData.getPublishYear());
        oldData.setQuantity(newData.getQuantity());
        oldData.setAvailableQuantity(oldData.getAvailableQuantity() + diff);
        oldData.setPrice(newData.getPrice());
        oldData.setCategory(newData.getCategory());
        oldData.setLocation(newData.getLocation());
        oldData.setDescription(newData.getDescription());
        if (newData.getCoverImage() != null && !newData.getCoverImage().isBlank()) {
            oldData.setCoverImage(newData.getCoverImage());
        }

        if (oldData.getAvailableQuantity() > 0) {
            oldData.setStatus(Book.BookStatus.AVAILABLE);
        } else {
            oldData.setStatus(Book.BookStatus.UNAVAILABLE);
        }

        try {
            return save(oldData);
        } catch (Exception e) {
            throw new RuntimeException(alert("Lỗi hệ thống! Không thể lưu thay đổi vào lúc này."));
        }
    }

    
    public Book updateInformation(Book newData) {
        if (newData == null || newData.getId() == null) {
            throw new RuntimeException("Không tìm thấy sách");
        }
        return updateInformation(newData.getId(), newData);
    }

    public void deleteBook(Long id) {
        confirmDelete(id);
    }

    
    public String requestDeleteBook(Long bookId) {
        String bookTitle = getBookTitle(bookId);
        String warningContent = "Bạn có chắc chắn muốn xóa sách [" + bookTitle + "] không? Hành động này không thể hoàn tác.";
        return displayDialog(warningContent);
    }

    
    public void confirmDelete(Long bookId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sách"));

        boolean isLoaned = checkBorrowStatus(bookId);
        boolean isReserved = checkReservationStatus(bookId);

        if (isLoaned || isReserved) {
            throw new RuntimeException(alert("Không thể xóa! Sách này đang được mượn hoặc có người đặt."));
        }

        try {
            bookRepository.delete(book);
            updateBookList();
        } catch (DataIntegrityViolationException e) {
            throw new RuntimeException("Lỗi hệ thống! Không thể xóa sách vào lúc này.");
        }
    }

    
    public boolean checkBorrowStatus(Long bookId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sách"));

        return borrowTicketRepository.existsByBookAndStatusIn(
                book,
                Arrays.asList(
                        BorrowTicket.BorrowStatus.BORROWING,
                        BorrowTicket.BorrowStatus.OVERDUE,
                        BorrowTicket.BorrowStatus.LOST
                )
        );
    }

    
    public boolean checkReservationStatus(Long bookId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sách"));

        return reservationRepository.existsByBookAndStatusIn(
                book,
                Arrays.asList(
                        Reservation.ReservationStatus.PENDING,
                        Reservation.ReservationStatus.APPROVED
                )
        );
    }

    
    public String getBookTitle(Long bookId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sách"));
        return book.getTitle();
    }

    
    public String displayDialog(String warningContent) {
        return warningContent;
    }

    
    public List<Book> updateBookList() {
        return bookRepository.findAll(Sort.by("createdAt").descending());
    }

    
    public Book updateStatus(Long bookId, Book.BookStatus status) {
        Book book = getBookDetails(bookId);
        book.setStatus(status);
        return save(book);
    }

    
    public Book updateStatus(Book book, Book.BookStatus status) {
        if (book == null) {
            throw new RuntimeException("Không tìm thấy sách");
        }
        book.setStatus(status);
        return save(book);
    }

    
    public String alert(String msg) {
        return msg;
    }

    public long countAll() {
        return bookRepository.count();
    }

    public boolean existsByIsbn(String isbn) {
        return bookRepository.existsByIsbn(isbn);
    }
}

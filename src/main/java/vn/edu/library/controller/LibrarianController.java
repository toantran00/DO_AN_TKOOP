package vn.edu.library.controller;

import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.edu.library.model.*;
import vn.edu.library.repository.UserRepository;
import vn.edu.library.service.*;
import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/librarian")
public class LibrarianController {

    private final ReaderService readerService;
    private final BookService bookService;
    private final BorrowService borrowService;
    private final ReservationService reservationService;
    private final PenaltyService penaltyService;
    private final InventoryService inventoryService;
    private final UserRepository userRepository;

    public LibrarianController(ReaderService readerService, BookService bookService,
                                BorrowService borrowService, ReservationService reservationService,
                                PenaltyService penaltyService, InventoryService inventoryService,
                                UserRepository userRepository) {
        this.readerService = readerService;
        this.bookService = bookService;
        this.borrowService = borrowService;
        this.reservationService = reservationService;
        this.penaltyService = penaltyService;
        this.inventoryService = inventoryService;
        this.userRepository = userRepository;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalBooks", bookService.countAll());
        model.addAttribute("totalReaders", readerService.countAll());
        model.addAttribute("totalBorrowing", borrowService.countBorrowing());
        model.addAttribute("pendingReservations", reservationService.countPending());
        model.addAttribute("overdueCount", borrowService.countOverdue());
        model.addAttribute("unpaidPenalties", penaltyService.countUnpaid());
        model.addAttribute("recentBorrows", borrowService.getByStatus(BorrowTicket.BorrowStatus.BORROWING));
        return "librarian/dashboard";
    }

    @GetMapping("/readers")
    public String readers(@RequestParam(defaultValue = "") String keyword,
                          @RequestParam(defaultValue = "0") int page, Model model) {
        Page<Reader> readers = keyword.isBlank()
                ? readerService.getAllReaders(page, 10)
                : readerService.searchReaders(keyword, page, 10);
        model.addAttribute("readers", readers);
        model.addAttribute("keyword", keyword);
        model.addAttribute("currentPage", page);
        return "librarian/readers/list";
    }

    @GetMapping({"reader/add", "/readers/add", "/readers/new"})
    public String newReaderForm(Model model) {
        model.addAttribute("reader", new Reader());
        model.addAttribute("cardStatuses", Reader.CardStatus.values());
        return "librarian/readers/form";
    }

    @PostMapping({"/readers/add", "/readers/new"})
    public String createReader(@ModelAttribute Reader readerForm,
                                @RequestParam(required = false) String cardExpiryDate,
                                RedirectAttributes ra) {
        String fullName = readerForm.getFullName();
        if (fullName == null || fullName.trim().length() < 2) {
            ra.addFlashAttribute("error", "Họ và tên phải có ít nhất 2 ký tự!");
            return "redirect:/librarian/readers/add";
        }
        String phone = readerForm.getPhone();
        if (phone == null || !phone.matches("^0\\d{9}$")) {
            ra.addFlashAttribute("error", "Số điện thoại phải đủ 10 chữ số và bắt đầu bằng 0!");
            return "redirect:/librarian/readers/add";
        }
        String email = readerForm.getEmail();
        if (email != null && !email.isBlank() && !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            ra.addFlashAttribute("error", "Email không đúng định dạng!");
            return "redirect:/librarian/readers/add";
        }
        try {
            LocalDate expiry = cardExpiryDate != null && !cardExpiryDate.isBlank()
                    ? LocalDate.parse(cardExpiryDate) : LocalDate.now().plusYears(2);
            readerService.createReader(fullName.trim(), email, phone, readerForm.getAddress(), expiry);
            ra.addFlashAttribute("success", "Tạo độc giả thành công!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/librarian/readers";
    }

    @GetMapping({"/readers/{id}", "/readers/view/{id}"})
    public String viewReader(@PathVariable Long id, Model model) {
        Reader reader = readerService.getReaderById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy độc giả"));
        model.addAttribute("reader", reader);
        model.addAttribute("borrows", borrowService.getByReader(reader));
        model.addAttribute("penalties", penaltyService.getPenaltiesByReader(reader));
        return "librarian/readers/view";
    }

    @GetMapping({"/readers/{id}/edit", "/readers/edit/{id}"})
    public String editReaderForm(@PathVariable Long id, Model model) {
        Reader reader = readerService.getReaderById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy độc giả"));
        model.addAttribute("reader", reader);
        model.addAttribute("cardStatuses", Reader.CardStatus.values());
        return "librarian/readers/form";
    }

    @PostMapping({"/readers/{id}/edit", "/readers/edit/{id}"})
    public String updateReader(@PathVariable Long id, @ModelAttribute Reader reader, RedirectAttributes ra) {
        String fullName = reader.getFullName();
        if (fullName == null || fullName.trim().length() < 2) {
            ra.addFlashAttribute("error", "Họ và tên phải có ít nhất 2 ký tự!");
            return "redirect:/librarian/readers/" + id + "/edit";
        }
        String phone = reader.getPhone();
        if (phone == null || !phone.matches("^0\\d{9}$")) {
            ra.addFlashAttribute("error", "Số điện thoại phải đủ 10 chữ số và bắt đầu bằng 0!");
            return "redirect:/librarian/readers/" + id + "/edit";
        }
        String email = reader.getEmail();
        if (email != null && !email.isBlank() && !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            ra.addFlashAttribute("error", "Email không đúng định dạng!");
            return "redirect:/librarian/readers/" + id + "/edit";
        }
        try {
            readerService.updateReader(id, reader); // service uses `id` from path, ignores any readerId in form
            ra.addFlashAttribute("success", "Cập nhật độc giả thành công!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/librarian/readers";
    }

    @PostMapping({"/readers/{id}/lock", "/readers/lock/{id}"})
    public String lockReader(@PathVariable Long id, RedirectAttributes ra) {
        readerService.lockReader(id);
        ra.addFlashAttribute("success", "Đã khóa thẻ độc giả!");
        return "redirect:/librarian/readers";
    }

    @PostMapping({"/readers/{id}/unlock", "/readers/unlock/{id}"})
    public String unlockReader(@PathVariable Long id, RedirectAttributes ra) {
        readerService.unlockReader(id);
        ra.addFlashAttribute("success", "Đã mở khóa thẻ độc giả!");
        return "redirect:/librarian/readers";
    }

    @PostMapping("/readers/delete/{id}")
    public String deleteReader(@PathVariable Long id, RedirectAttributes ra) {
        try {
            readerService.deleteReader(id);
            ra.addFlashAttribute("success", "Đã xóa độc giả!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/librarian/readers";
    }

    @GetMapping("/books")
    public String books(@RequestParam(defaultValue = "") String keyword,
                        @RequestParam(defaultValue = "0") int page, Model model) {
        Page<Book> books = keyword.isBlank()
                ? bookService.getAllBooks(page, 10)
                : bookService.searchBooks(keyword, page, 10);
        model.addAttribute("books", books);
        model.addAttribute("keyword", keyword);
        model.addAttribute("currentPage", page);
        return "librarian/books/list";
    }

    @GetMapping({"/books/new", "/books/add"})
    public String newBookForm(Model model) {
        return requestAddBook(model);
    }

    public String requestAddBook(Model model) {
        model.addAttribute("book", new Book());
        return display(model);
    }

    public String display(Model inputForm) {
        return "librarian/books/form";
    }

    @PostMapping({"/books/new", "/books/add"})
    public String createBook(@ModelAttribute Book book,
                              @RequestParam(value = "coverFile", required = false) MultipartFile coverFile,
                              RedirectAttributes ra) {
        return confirmAddBook(book, coverFile, ra);
    }

    public String confirmAddBook(@ModelAttribute Book book,
                                 @RequestParam(value = "coverFile", required = false) MultipartFile coverFile,
                                 RedirectAttributes ra) {
        if (book.getTitle() == null || book.getTitle().trim().isEmpty()) {
            return resultNotification(ra, false, "Vui lòng nhập đầy đủ và chính xác các thông tin bắt buộc!", true);
        }
        if (book.getAuthor() == null || book.getAuthor().trim().isEmpty()) {
            return resultNotification(ra, false, "Vui lòng nhập đầy đủ và chính xác các thông tin bắt buộc!", true);
        }
        String isbn = book.getIsbn();
        if (isbn != null) {
            isbn = isbn.trim();
            book.setIsbn(isbn.isEmpty() ? null : isbn);
        }
        if (isbn != null && !isbn.isBlank() && !isbn.matches("^[\\d\\-X]{5,20}$")) {
            return resultNotification(ra, false, "Vui lòng nhập đầy đủ và chính xác các thông tin bắt buộc!", true);
        }
        if (bookService.checkISBN(isbn)) {
            return resultNotification(ra, false, "Sách này đã tồn tại. Vui lòng thêm sách khác!", true);
        }
        Integer year = book.getPublishYear();
        if (year != null && (year < 1900 || year > 2030)) {
            return resultNotification(ra, false, "Vui lòng nhập đầy đủ và chính xác các thông tin bắt buộc!", true);
        }
        if (book.getQuantity() <= 0) {
            return resultNotification(ra, false, "Vui lòng nhập đầy đủ và chính xác các thông tin bắt buộc!", true);
        }
        if (book.getPrice() <= 0) {
            return resultNotification(ra, false, "Vui lòng nhập đầy đủ và chính xác các thông tin bắt buộc!", true);
        }
        try {
            if (coverFile != null && !coverFile.isEmpty()) {
                String savedName = saveBookCover(coverFile);
                book.setCoverImage("/uploads/books/" + savedName);
            }
            bookService.confirmAddBook(book);
            return resultNotification(ra, true, "Thêm sách mới thành công!", false);
        } catch (Exception e) {
            return resultNotification(ra, false, "Lỗi hệ thống! Không thể lưu sách mới.", true);
        }
    }

    private String resultNotification(RedirectAttributes ra, boolean success, String message, boolean backToForm) {
        if (success) {
            ra.addFlashAttribute("success", message);
            return "redirect:/librarian/books";
        }
        ra.addFlashAttribute("error", message);
        return backToForm ? "redirect:/librarian/books/add" : "redirect:/librarian/books";
    }

    @GetMapping({"/books/{id}/edit", "/books/edit/{id}"})
    public String editBookForm(@PathVariable Long id, Model model) {
        return requestBookUpdate(id, model);
    }

    public String requestBookUpdate(Long bookId, Model model) {
        Book existingData = getBookDetails(bookId);
        return displayForm(existingData, model);
    }

    public Book getBookDetails(Long bookId) {
        return bookService.getBookDetails(bookId);
    }

    public String displayForm(Book existingData, Model model) {
        model.addAttribute("book", existingData);
        return "librarian/books/form";
    }

    public String showEditForm(Book existingData, Model model) {
        return displayForm(existingData, model);
    }

    @PostMapping({"/books/{id}/edit", "/books/edit/{id}"})
    public String updateBook(@PathVariable Long id,
                              @ModelAttribute Book book,
                              @RequestParam(value = "coverFile", required = false) MultipartFile coverFile,
                              RedirectAttributes ra) {
        return confirmBookUpdate(id, book, coverFile, ra);
    }

    public String confirmBookUpdate(@PathVariable Long bookId,
                                    @ModelAttribute Book newData,
                                    @RequestParam(value = "coverFile", required = false) MultipartFile coverFile,
                                    RedirectAttributes ra) {
        try {
            if (coverFile != null && !coverFile.isEmpty()) {
                String savedName = saveBookCover(coverFile);
                newData.setCoverImage("/uploads/books/" + savedName);
            }
            bookService.confirmBookUpdate(bookId, newData);
            ra.addFlashAttribute("success", "Cập nhật thông tin sách thành công!");
            return "redirect:/librarian/books";
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/librarian/books/" + bookId + "/edit";
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Lỗi hệ thống! Không thể lưu thay đổi vào lúc này.");
            return "redirect:/librarian/books/" + bookId + "/edit";
        }
    }

    /** Lưu file ảnh bìa vào thư mục uploads/books/, trả về tên file đã lưu */
    private String saveBookCover(MultipartFile file) throws IOException {
        String originalName = file.getOriginalFilename();
        String ext = (originalName != null && originalName.contains("."))
                ? originalName.substring(originalName.lastIndexOf('.')) : ".jpg";
        String fileName = UUID.randomUUID().toString() + ext;
        Path uploadDir = Paths.get("uploads", "books");
        Files.createDirectories(uploadDir);
        Files.copy(file.getInputStream(), uploadDir.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
        return fileName;
    }

    @PostMapping({"/books/{id}/delete", "/books/delete/{id}"})
    public String deleteBook(@PathVariable Long id, RedirectAttributes ra) {
        return confirmDeletion(id, ra);
    }

    public String requestBookDeletion(Long bookId) {
        return bookService.requestDeleteBook(bookId);
    }

    public String requestDeleteBook(Long bookId) {
        return requestBookDeletion(bookId);
    }

    public String confirmDeletion(Long id, RedirectAttributes ra) {
        try {
            requestBookDeletion(id);
            bookService.deleteBook(id);
            ra.addFlashAttribute("success", "Xóa sách thành công!");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Lỗi hệ thống! Không thể xóa sách vào lúc này.");
        }
        return "redirect:/librarian/books";
    }

    public String confirmDelete(Long id, RedirectAttributes ra) {
        return confirmDeletion(id, ra);
    }

    @GetMapping("/borrow-return")
    public String borrowReturn(@RequestParam(defaultValue = "") String keyword,
                               @RequestParam(defaultValue = "0") int page, Model model) {
        Page<BorrowTicket> tickets = keyword.isBlank()
                ? borrowService.getAllBorrowTickets(page, 10)
                : borrowService.searchBorrowTickets(keyword, page, 10);
        model.addAttribute("tickets", tickets);
        model.addAttribute("keyword", keyword);
        model.addAttribute("currentPage", page);
        model.addAttribute("readers", readerService.getAllReaders(0, 200).getContent());
        model.addAttribute("books", bookService.getAvailableBooks(0, 200).getContent());
        model.addAttribute("approvedReservations", reservationService.getApprovedReservationsForBorrow());
        return "librarian/borrow-return";
    }

    @GetMapping("/borrow-return/new")
    public String newBorrowForm(Model model) {
        return "redirect:/librarian/borrow-return";
    }

    @GetMapping("/return/{id}")
    public String returnForm(@PathVariable Long id, Model model, RedirectAttributes ra) {
        BorrowTicket ticket = borrowService.getById(id)
                .orElse(null);
        if (ticket == null) {
            ra.addFlashAttribute("error", "Không tìm thấy phiếu mượn.");
            return "redirect:/librarian/borrow-return";
        }
        if (ticket.getStatus() == BorrowTicket.BorrowStatus.RETURNED) {
            ra.addFlashAttribute("error", "Phiếu mượn này đã trả sách.");
            return "redirect:/librarian/borrow-return";
        }

        PenaltyService.FineCalculationResult preview = penaltyService.calculateFine(id, Penalty.DamageLevel.NONE);
        model.addAttribute("ticket", ticket);
        model.addAttribute("overdueDays", preview.getOverdueDays());
        model.addAttribute("overdueFine", preview.getOverdueFine());
        model.addAttribute("damageLevels", Penalty.DamageLevel.values());
        return "librarian/return-form";
    }

    @PostMapping("/return/{id}")
    public String confirmReturn(@PathVariable Long id,
                                @RequestParam(required = false) String damageLevel,
                                @RequestParam(required = false) String reason,
                                @RequestParam(required = false) String notes,
                                @RequestParam(required = false) String action,
                                RedirectAttributes ra) {
        if ("cancel".equalsIgnoreCase(action)) {
            ra.addFlashAttribute("success", "Đã hủy xử lý vi phạm. Không có dữ liệu nào được lưu.");
            return "redirect:/librarian/borrow-return";
        }

        try {
            Penalty.DamageLevel level = damageLevel != null && !damageLevel.isBlank()
                    ? Penalty.DamageLevel.valueOf(damageLevel)
                    : Penalty.DamageLevel.NONE;

            String mergedReason = reason;
            if (notes != null && !notes.isBlank()) {
                mergedReason = (mergedReason == null || mergedReason.isBlank())
                        ? notes
                        : (mergedReason + " | Ghi chú: " + notes);
            }

            PenaltyService.ReturnProcessingResult result = penaltyService.confirmReturn(id, level, mergedReason);

            String message = result.getPenalty() != null
                    ? "Ghi nhận vi phạm thành công. Tổng phạt: "
                    + String.format("%,.0f", result.getPenalty().getTotalFine()).replace(',', '.') + " đ"
                    : "Xác nhận trả sách thành công. Không phát sinh vi phạm.";

            if (result.isCardLocked()) {
                message += " CẢNH BÁO: Thẻ độc giả đã bị KHÓA do nợ quá hạn mức!";
            }
            ra.addFlashAttribute("success", message);
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/librarian/return/" + id;
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Lỗi hệ thống! Không thể lưu thông tin phạt.");
            return "redirect:/librarian/return/" + id;
        }
        return "redirect:/librarian/borrow-return";
    }

    @PostMapping("/borrow-return/borrow")
    public String borrowBook(@RequestParam Long readerId, @RequestParam Long bookId,
                              @RequestParam(defaultValue = "14") int days,
                              Authentication auth, RedirectAttributes ra) {
        try {
            borrowService.borrowBook(readerId, bookId, days, null);
            ra.addFlashAttribute("success", "Cho mượn sách thành công!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/librarian/borrow-return";
    }

    @PostMapping("/borrow-return/borrow-from-reservation")
    public String borrowFromApprovedReservation(@RequestParam Long reservationId,
                                                @RequestParam Long readerId,
                                                @RequestParam Long bookId,
                                                @RequestParam String dueDate,
                                                RedirectAttributes ra) {
        try {
            Reservation reservation = reservationService
                    .getApprovedReservationForBorrow(reservationId, readerId, bookId);

            LocalDate parsedDueDate = LocalDate.parse(dueDate);
            long dayDiff = ChronoUnit.DAYS.between(LocalDate.now(), parsedDueDate);
            if (dayDiff < 0) {
                throw new RuntimeException("Hạn trả phải từ ngày hôm nay trở đi!");
            }

            BorrowTicket ticket = borrowService.borrowBook(
                    reservation.getReader().getId(),
                    reservation.getBook().getId(),
                    (int) dayDiff,
                    null
            );
            reservationService.completeReservationAfterBorrow(reservationId, ticket.getBorrowTicketId());

            ra.addFlashAttribute("success", "Cho mượn từ yêu cầu đặt sách thành công!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/librarian/borrow-return";
    }

    @PostMapping("/borrow-return/return/{id}")
    public String returnBook(@PathVariable Long id, RedirectAttributes ra) {
        try {
            return "redirect:/librarian/return/" + id;
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/librarian/borrow-return";
    }

    @GetMapping("/reservations")
    public String reservations(@RequestParam(defaultValue = "") String keyword,
                               @RequestParam(defaultValue = "0") int page, Model model) {
        Page<Reservation> reservations = keyword.isBlank()
                ? reservationService.getAllReservations(page, 10)
                : reservationService.searchReservations(keyword, page, 10);
        model.addAttribute("reservations", reservations);
        model.addAttribute("keyword", keyword);
        model.addAttribute("currentPage", page);
        return "librarian/reservations";
    }

    @PostMapping({"/reservations/{id}/approve", "/reservations/approve/{id}"})
    public String approveReservation(@PathVariable Long id, RedirectAttributes ra) {
        try {
            reservationService.approveReservation(id);
            ra.addFlashAttribute("success", "Đã duyệt yêu cầu đặt sách!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/librarian/reservations";
    }

    @PostMapping({"/reservations/{id}/reject", "/reservations/reject/{id}"})
    public String rejectReservation(@PathVariable Long id,
                                     @RequestParam(required = false) String reason,
                                     RedirectAttributes ra) {
        try {
            reservationService.rejectReservation(id, reason);
            ra.addFlashAttribute("success", "Đã từ chối yêu cầu!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/librarian/reservations";
    }

    @GetMapping("/penalties")
    public String penalties(@RequestParam(defaultValue = "") String keyword,
                            @RequestParam(defaultValue = "0") int page, Model model) {
        Page<Penalty> penalties = keyword.isBlank()
                ? penaltyService.getAllPenalties(page, 10)
                : penaltyService.searchPenalties(keyword, page, 10);
        model.addAttribute("penalties", penalties);
        model.addAttribute("keyword", keyword);
        model.addAttribute("currentPage", page);
        return "librarian/penalties";
    }

    @PostMapping("/penalties/create")
    public String createPenalty(@RequestParam Long borrowTicketId,
                                 @RequestParam(required = false) String damageLevel,
                                 @RequestParam(required = false) String reason,
                                 RedirectAttributes ra) {
        try {
            Penalty.DamageLevel level = damageLevel != null && !damageLevel.isBlank()
                    ? Penalty.DamageLevel.valueOf(damageLevel) : Penalty.DamageLevel.NONE;
            penaltyService.createPenalty(borrowTicketId, level, reason);
            ra.addFlashAttribute("success", "Tạo phiếu phạt thành công!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/librarian/penalties";
    }

    @PostMapping({"/penalties/{id}/pay", "/penalties/pay/{id}"})
    public String confirmPayment(@PathVariable Long id, RedirectAttributes ra) {
        try {
            penaltyService.confirmPayment(id);
            ra.addFlashAttribute("success", "Xác nhận thanh toán thành công!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/librarian/penalties";
    }

    @GetMapping("/inventory")
    public String inventory(Model model) {
        model.addAttribute("sessions", inventoryService.getAllSessions());
        model.addAttribute("availableShelves", inventoryService.getAvailableShelves());
        return "librarian/inventory/list";
    }

    @PostMapping({"/inventory/new", "/inventory/start"})
    public String createInventorySession(@RequestParam String sessionName,
                                          @RequestParam(required = false) String notes,
                                          Authentication auth, RedirectAttributes ra) {
        try {
            if (notes == null || notes.isBlank()) {
                ra.addFlashAttribute("error", "Vui lòng chọn khu vực/kệ cần kiểm kê.");
                return "redirect:/librarian/inventory";
            }
            User user = userRepository.findByUsername(auth.getName()).orElse(null);
            InventorySession session = inventoryService.createSession(sessionName, notes.trim(), user);
            return "redirect:/librarian/inventory/" + session.getId();
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Lỗi: " + e.getMessage());
            return "redirect:/librarian/inventory";
        }
    }

    @GetMapping("/inventory/{id}")
    public String inventoryDetail(@PathVariable Long id, Model model) {
        InventorySession session = inventoryService.getSessionById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy phiên kiểm kho"));
        List<Inventory> records = inventoryService.getRecordsBySession(id);
        List<Book> expectedBooks = inventoryService.getExpectedBooksForSession(id);
        List<Book> unscannedBooks = inventoryService.getUnscannedBooks(id);
        String missingBookSummary = unscannedBooks.stream()
                .map(b -> b.getBookId() + " - " + b.getTitle())
                .reduce((a, b) -> a + "\n" + b)
                .orElse("");
        model.addAttribute("inventorySession", session);
        model.addAttribute("records", records);
        model.addAttribute("expectedBooks", expectedBooks);
        model.addAttribute("unscannedBooks", unscannedBooks);
        model.addAttribute("missingBookSummary", missingBookSummary);
        return "librarian/inventory/detail";
    }

    @PostMapping("/inventory/{id}/check")
    public String checkInventoryBook(@PathVariable Long id,
                                     @RequestParam Long bookId,
                                     @RequestParam Inventory.CheckStatus checkStatus,
                                     @RequestParam(required = false) String location,
                                     @RequestParam(required = false) String damageNotes,
                                     Authentication auth,
                                     RedirectAttributes ra) {
        return checkBook(id, bookId, checkStatus, location, damageNotes, auth, ra);
    }

    public String checkBook(Long id,
                            Long bookId,
                            Inventory.CheckStatus checkStatus,
                            String location,
                            String damageNotes,
                            Authentication auth,
                            RedirectAttributes ra) {
        try {
            User user = userRepository.findByUsername(auth.getName()).orElse(null);
            Inventory record = inventoryService.checkBook(id, bookId, checkStatus, location, damageNotes, user);

            String message;
            if (record.getDiscrepancyType() == Inventory.DiscrepancyType.NONE) {
                message = "Đã đối chiếu: khớp vị trí và trạng thái bình thường.";
            } else if (record.getDiscrepancyType() == Inventory.DiscrepancyType.MISPLACED) {
                message = inventoryService.alert("Sách thuộc kệ khác, không thuộc khu vực hiện tại.");
            } else if (record.getDiscrepancyType() == Inventory.DiscrepancyType.DAMAGED) {
                message = inventoryService.alert("Đã ghi nhận tình trạng hư hỏng của sách.");
            } else {
                message = inventoryService.alert("Đã ghi nhận sai lệch kiểm kê.");
            }
            ra.addFlashAttribute("success", message);
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/librarian/inventory/" + id;
    }

    @PostMapping("/inventory/{id}/draft")
    public String saveInventoryDraft(@PathVariable Long id, RedirectAttributes ra) {
        return confirmCompletion(id, true, ra);
    }

    @PostMapping("/inventory/{id}/complete")
    public String completeInventory(@PathVariable Long id, RedirectAttributes ra) {
        return confirmCompletion(id, false, ra);
    }

    public String confirmCompletion(Long id, boolean isDraft, RedirectAttributes ra) {
        try {
            inventoryService.confirmCompletion(id, isDraft);
            ra.addFlashAttribute("success", isDraft
                    ? "Đã lưu tiến độ kiểm kê."
                    : "Hoàn thành phiên kiểm kho!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return isDraft ? "redirect:/librarian/inventory/" + id : "redirect:/librarian/inventory";
    }
}

package vn.edu.library.controller;

import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.edu.library.model.*;
import vn.edu.library.repository.BookRepository;
import vn.edu.library.repository.ReaderRepository;
import vn.edu.library.repository.UserRepository;
import vn.edu.library.service.*;
import java.util.Collections;
import java.util.List;

@Controller
@RequestMapping("/user")
public class UserController {

    private final BookService bookService;
    private final ReaderService readerService;
    private final BorrowService borrowService;
    private final ReservationService reservationService;
    private final PenaltyService penaltyService;
    private final UserRepository userRepository;
    private final ReaderRepository readerRepository;
    private final BookRepository bookRepository;

    public UserController(BookService bookService, ReaderService readerService,
                           BorrowService borrowService, ReservationService reservationService,
                           PenaltyService penaltyService, UserRepository userRepository,
                           ReaderRepository readerRepository, BookRepository bookRepository) {
        this.bookService = bookService;
        this.readerService = readerService;
        this.borrowService = borrowService;
        this.reservationService = reservationService;
        this.penaltyService = penaltyService;
        this.userRepository = userRepository;
        this.readerRepository = readerRepository;
        this.bookRepository = bookRepository;
    }

    private User currentUser(Authentication auth) {
        if (auth == null) return null;
        return userRepository.findByUsername(auth.getName()).orElse(null);
    }

    private Reader getCurrentReader(Authentication auth) {
        User u = currentUser(auth);
        if (u == null) return null;
        return readerRepository.findByUser_Id(u.getId()).orElse(null);
    }

    
    @GetMapping("/home")
    public String home(@RequestParam(defaultValue = "") String keyword,
                       @RequestParam(defaultValue = "") String category,
                       @RequestParam(defaultValue = "0") int page, Model model) {
        org.springframework.data.domain.PageRequest pageReq =
                org.springframework.data.domain.PageRequest.of(page, 8,
                        org.springframework.data.domain.Sort.by("createdAt").descending());
        Page<Book> books;
        if (!category.isBlank() && !keyword.isBlank()) {
            books = bookRepository.findByCategoryAndKeyword(category, keyword, pageReq);
        } else if (!category.isBlank()) {
            books = bookRepository.findByCategory(category, pageReq);
        } else if (!keyword.isBlank()) {
            books = bookService.searchBooks(keyword, page, 8);
        } else {
            books = bookService.getAllBooks(page, 8);
        }
        // Get distinct categories efficiently via DB query
        List<String> categories = bookRepository.findDistinctCategories();
        model.addAttribute("books", books);
        model.addAttribute("keyword", keyword);
        model.addAttribute("category", category);
        model.addAttribute("categories", categories);
        model.addAttribute("currentPage", page);
        return "user/home";
    }

    
    @GetMapping("/profile")
    public String profile(Authentication auth, Model model) {
        User user = currentUser(auth);
        Reader reader = getCurrentReader(auth);
        if (user == null) return "redirect:/login";
        model.addAttribute("currentUser", user);
        model.addAttribute("reader", reader);
        if (reader != null) {
            model.addAttribute("borrowTickets", borrowService.getByReader(reader));
            model.addAttribute("reservations", reservationService.getReservationsByReader(reader));
            List<vn.edu.library.model.Penalty> allPenalties = penaltyService.getPenaltiesByReader(reader);
            List<vn.edu.library.model.Penalty> unpaid = allPenalties.stream()
                    .filter(p -> p.getStatus() == vn.edu.library.model.Penalty.PenaltyStatus.UNPAID)
                    .collect(java.util.stream.Collectors.toList());
            model.addAttribute("penalties", allPenalties);
            model.addAttribute("unpaidPenalties", unpaid);
        } else {
            model.addAttribute("borrowTickets", java.util.Collections.emptyList());
            model.addAttribute("reservations", java.util.Collections.emptyList());
            model.addAttribute("penalties", java.util.Collections.emptyList());
            model.addAttribute("unpaidPenalties", java.util.Collections.emptyList());
        }
        return "user/profile";
    }

    
    @GetMapping("/reservations")
    public String reservations(@RequestParam(defaultValue = "") String keyword,
                               @RequestParam(defaultValue = "0") int page,
                               Authentication auth, Model model) {
        Reader reader = getCurrentReader(auth);
        Page<Book> books = keyword.isBlank()
                ? bookService.getAllBooks(page, 8)
                : bookService.searchBooks(keyword, page, 8);
        model.addAttribute("books", books);
        model.addAttribute("keyword", keyword);
        model.addAttribute("currentPage", page);
        model.addAttribute("activeReservationCount", 0L);
        if (reader != null) {
            model.addAttribute("myReservations", reservationService.getReservationsByReader(reader));
            model.addAttribute("activeReservationCount", reservationService.countActiveReservationSlotsByReader(reader.getId()));
        }
        return "user/reservations";
    }

    @PostMapping("/reservations/request")
    public String requestReservation(@RequestParam Long bookId,
                                     @RequestParam(defaultValue = "reservations") String redirectTo,
                                     Authentication auth, RedirectAttributes ra) {
        return requestBookReservation(bookId, redirectTo, auth, ra);
    }

    
    public String requestBookReservation(Long bookId, String redirectTo, Authentication auth, RedirectAttributes ra) {
        Reader reader = getCurrentReader(auth);
        String redirectUrl = "home".equals(redirectTo) ? "redirect:/user/home" : "redirect:/user/reservations";
        if (reader == null) {
            ra.addFlashAttribute("error", "Bạn chưa có thẻ độc giả!");
            return redirectUrl;
        }
        try {
            reservationService.requestReservation(reader.getId(), bookId);
            ra.addFlashAttribute("success", reservationService.displayMessage());
        } catch (RuntimeException e) {
            String msg = e.getMessage();
            if (msg == null || msg.isBlank()) {
                msg = "Lỗi hệ thống, vui lòng thử lại sau.";
            }
            ra.addFlashAttribute("error", msg);
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Lỗi hệ thống, vui lòng thử lại sau.");
        }
        return redirectUrl;
    }

    @PostMapping("/reservations/cancel/{id}")
    public String cancelReservation(@PathVariable Long id, RedirectAttributes ra) {
        try {
            reservationService.cancelReservation(id);
            ra.addFlashAttribute("success", "Đã hủy đặt sách!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/user/reservations";
    }

    
    @GetMapping("/books/{id}")
    public String bookDetail(@PathVariable Long id, Model model) {
        Book book = bookService.getBookById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sách"));
        model.addAttribute("book", book);
        return "user/book-detail";
    }
}

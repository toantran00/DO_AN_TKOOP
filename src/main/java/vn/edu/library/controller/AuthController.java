package vn.edu.library.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.ui.Model;
import vn.edu.library.service.*;

@Controller
public class AuthController {

    private final BookService bookService;
    private final ReaderService readerService;
    private final BorrowService borrowService;
    private final ReservationService reservationService;

    public AuthController(BookService bookService, ReaderService readerService,
                           BorrowService borrowService, ReservationService reservationService) {
        this.bookService = bookService;
        this.readerService = readerService;
        this.borrowService = borrowService;
        this.reservationService = reservationService;
    }

    @GetMapping("/")
    public String root(Authentication auth) {
        return (auth == null) ? "redirect:/login" : "redirect:/dashboard";
    }

    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String error,
                             @RequestParam(required = false) String logout,
                             Model model) {
        if (error != null) model.addAttribute("error", "Tên đăng nhập hoặc mật khẩu không đúng!");
        if (logout != null) model.addAttribute("message", "Đăng xuất thành công!");
        return "login";
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication auth, Model model) {
        if (auth == null) return "redirect:/login";

        boolean isLibrarian = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_LIBRARIAN"));

        if (isLibrarian) {
            return "redirect:/librarian/dashboard";
        } else {
            return "redirect:/user/home";
        }
    }

    @GetMapping("/access-denied")
    public String accessDenied() {
        return "access-denied";
    }
}

package vn.edu.library.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import vn.edu.library.model.*;
import vn.edu.library.repository.*;
import java.time.LocalDate;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ReaderRepository readerRepository;
    private final BookRepository bookRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, ReaderRepository readerRepository,
                            BookRepository bookRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.readerRepository = readerRepository;
        this.bookRepository = bookRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        
        if (!userRepository.existsByUsername("admin")) {
            User admin = User.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin123"))
                    .email("admin@library.vn")
                    .fullName("Nguyễn Văn Admin")
                    .phone("0901234567")
                    .role(User.Role.LIBRARIAN)
                    .enabled(true)
                    .build();
            userRepository.save(admin);
            System.out.println("✅ Tạo tài khoản admin: admin / admin123");
        }

        
        if (!userRepository.existsByUsername("user1")) {
            User user1 = User.builder()
                    .username("user1")
                    .password(passwordEncoder.encode("user123"))
                    .email("user1@library.vn")
                    .fullName("Trần Thị Bình")
                    .phone("0912345678")
                    .role(User.Role.USER)
                    .enabled(true)
                    .build();
            user1 = userRepository.save(user1);

            Reader reader1 = Reader.builder()
                    .readerId("DG001")
                    .fullName("Trần Thị Bình")
                    .email("user1@library.vn")
                    .phone("0912345678")
                    .address("123 Đường ABC, Q.1, TP.HCM")
                    .cardStatus(Reader.CardStatus.ACTIVE)
                    .debt(0.0)
                    .cardExpiryDate(LocalDate.now().plusYears(2))
                    .user(user1)
                    .build();
            readerRepository.save(reader1);
            System.out.println("✅ Tạo tài khoản user1: user1 / user123");
        }

        
        if (bookRepository.count() == 0) {
            createSampleBooks();
            System.out.println("✅ Tạo dữ liệu sách mẫu (12 cuốn)");
        }
    }

    private void createSampleBooks() {
        String[][] books = {
            {"SACH0001","Lập Trình Java Cơ Bản","Nguyễn Văn A","978-604-0001","NXB Giáo Dục","2022","5","150000","Lập trình","A1-01","Sách nhập môn Java"},
            {"SACH0002","Cấu Trúc Dữ Liệu và Giải Thuật","Trần Thị B","978-604-0002","NXB ĐHQG","2021","3","180000","Lập trình","A1-02","CTDL cơ bản và nâng cao"},
            {"SACH0003","Lập Trình Web với Spring Boot","Lê Văn C","978-604-0003","NXB Bách Khoa","2023","4","200000","Lập trình","A2-01","Spring Boot framework"},
            {"SACH0004","Cơ Sở Dữ Liệu","Phạm Thị D","978-604-0004","NXB Giáo Dục","2020","6","160000","CSDL","B1-01","SQL và thiết kế CSDL"},
            {"SACH0005","Toán Rời Rạc","Hoàng Văn E","978-604-0005","NXB ĐHQG","2019","8","130000","Toán học","C1-01","Toán học ứng dụng trong CNTT"},
            {"SACH0006","Mạng Máy Tính","Nguyễn Thị F","978-604-0006","NXB Bách Khoa","2022","4","175000","Mạng","B2-01","TCP/IP và giao thức mạng"},
            {"SACH0007","Trí Tuệ Nhân Tạo","Vũ Văn G","978-604-0007","NXB Giáo Dục","2023","3","250000","AI/ML","A3-01","Machine Learning và Deep Learning"},
            {"SACH0008","Lập Trình Python","Đỗ Thị H","978-604-0008","NXB ĐHQG","2022","5","145000","Lập trình","A1-03","Python từ cơ bản đến nâng cao"},
            {"SACH0009","Kiến Trúc Máy Tính","Bùi Văn I","978-604-0009","NXB Bách Khoa","2021","4","170000","Phần cứng","D1-01","Kiến trúc và tổ chức máy tính"},
            {"SACH0010","Lập Trình Hướng Đối Tượng","Trịnh Thị K","978-604-0010","NXB Giáo Dục","2023","6","155000","Lập trình","A2-02","OOP với Java và C++"},
            {"SACH0011","An Toàn Thông Tin","Lý Văn L","978-604-0011","NXB Bách Khoa","2022","3","190000","Bảo mật","E1-01","Cryptography và network security"},
            {"SACH0012","Phát Triển Ứng Dụng Di Động","Mai Thị M","978-604-0012","NXB ĐHQG","2023","4","220000","Lập trình","A3-02","Android và iOS development"},
        };

        for (String[] b : books) {
            int qty = Integer.parseInt(b[6]);
            Book book = Book.builder()
                    .bookId(b[0]).title(b[1]).author(b[2]).isbn(b[3])
                    .publisher(b[4]).publishYear(Integer.parseInt(b[5]))
                    .quantity(qty).availableQuantity(qty)
                    .price(Double.parseDouble(b[7]))
                    .category(b[8]).location(b[9]).description(b[10])
                    .status(Book.BookStatus.AVAILABLE)
                    .build();
            bookRepository.save(book);
        }
    }
}

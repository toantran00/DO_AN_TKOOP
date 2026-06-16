package vn.edu.library.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.library.model.Reader;
import vn.edu.library.model.User;
import vn.edu.library.repository.ReaderRepository;
import vn.edu.library.repository.UserRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ReaderService {

    private final ReaderRepository readerRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public ReaderService(ReaderRepository readerRepository, UserRepository userRepository,
                         PasswordEncoder passwordEncoder) {
        this.readerRepository = readerRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Page<Reader> getAllReaders(int page, int size) {
        return readerRepository.findAll(PageRequest.of(page, size, Sort.by("createdAt").descending()));
    }

    public Page<Reader> searchReaders(String keyword, int page, int size) {
        if (keyword == null || keyword.isBlank()) {
            return readerRepository.findAll(PageRequest.of(page, size));
        }
        return readerRepository.searchReaders(keyword, PageRequest.of(page, size));
    }

    public Optional<Reader> getReaderById(Long id) {
        return readerRepository.findById(id);
    }

    public Optional<Reader> getReaderByReaderId(String readerId) {
        return readerRepository.findByReaderId(readerId);
    }

    public Optional<Reader> getReaderByUserId(Long userId) {
        return readerRepository.findByUser_Id(userId);
    }

    public Reader createReader(String fullName, String email, String phone,
                               String address, LocalDate expiryDate) {
        
        String baseUsername;
        if (email != null && !email.isBlank() && email.contains("@")) {
            baseUsername = email.split("@")[0].replaceAll("[^a-zA-Z0-9]", "");
        } else {
            baseUsername = "reader";
        }
        if (baseUsername.isBlank()) baseUsername = "reader";
        String username = baseUsername + (System.currentTimeMillis() % 100000);
        User user = User.builder()
                .username(username)
                .password(passwordEncoder.encode("reader123"))
                .email(email)
                .fullName(fullName)
                .phone(phone)
                .role(User.Role.USER)
                .enabled(true)
                .build();
        user = userRepository.save(user);

        
        long count = readerRepository.count();
        String candidateReaderId;
        do {
            count++;
            candidateReaderId = String.format("DG%04d", count);
        } while (readerRepository.findByReaderId(candidateReaderId).isPresent());
        Reader reader = Reader.builder()
                .readerId(candidateReaderId)
                .fullName(fullName)
                .email(email)
                .phone(phone)
                .address(address)
                .cardStatus(Reader.CardStatus.ACTIVE)
                .debt(0.0)
                .cardExpiryDate(expiryDate != null ? expiryDate : LocalDate.now().plusYears(2))
                .user(user)
                .build();
        return readerRepository.save(reader);
    }

    public Reader updateReader(Long id, Reader updated) {
        Reader existing = readerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy độc giả"));
        existing.setFullName(updated.getFullName());
        existing.setEmail(updated.getEmail());
        existing.setPhone(updated.getPhone());
        existing.setAddress(updated.getAddress());
        existing.setCardStatus(updated.getCardStatus());
        existing.setCardExpiryDate(updated.getCardExpiryDate());
        return readerRepository.save(existing);
    }

    public void lockReader(Long id) {
        Reader r = readerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy độc giả"));
        r.setCardStatus(Reader.CardStatus.LOCKED);
        readerRepository.save(r);
    }

    public void unlockReader(Long id) {
        Reader r = readerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy độc giả"));
        r.setCardStatus(Reader.CardStatus.ACTIVE);
        readerRepository.save(r);
    }

    public void deleteReader(Long id) {
        readerRepository.deleteById(id);
    }

    public long countAll() {
        return readerRepository.count();
    }

    public List<Reader> findByCardStatus(Reader.CardStatus status) {
        return readerRepository.findByCardStatus(status);
    }
}

package vn.edu.library.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.library.model.Reader;
import java.util.List;
import java.util.Optional;

public interface ReaderRepository extends JpaRepository<Reader, Long> {
    Optional<Reader> findByReaderId(String readerId);
    Optional<Reader> findByEmail(String email);
    Optional<Reader> findByUser_Id(Long userId);

    @Query("SELECT r FROM Reader r WHERE " +
           "LOWER(r.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(r.readerId) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(r.email) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Reader> searchReaders(@Param("keyword") String keyword, Pageable pageable);

    List<Reader> findByCardStatus(Reader.CardStatus status);
    boolean existsByReaderId(String readerId);
    boolean existsByEmail(String email);
}

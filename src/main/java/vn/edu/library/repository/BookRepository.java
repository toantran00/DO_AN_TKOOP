package vn.edu.library.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.library.model.Book;
import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {
    Optional<Book> findByBookId(String bookId);
    Optional<Book> findByIsbn(String isbn);
    boolean existsByIsbn(String isbn);
    boolean existsByIsbnAndIdNot(String isbn, Long id);
    boolean existsByBookId(String bookId);

    @Query("SELECT b FROM Book b WHERE " +
           "LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(b.author) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(b.isbn) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(b.category) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Book> searchBooks(@Param("keyword") String keyword, Pageable pageable);

    Page<Book> findByCategory(String category, Pageable pageable);
    List<Book> findByStatusAndAvailableQuantityGreaterThan(Book.BookStatus status, int qty);

    @Query("SELECT b FROM Book b WHERE b.availableQuantity > 0")
    Page<Book> findAvailableBooks(Pageable pageable);

    @Query("SELECT DISTINCT b.location FROM Book b WHERE b.location IS NOT NULL AND TRIM(b.location) <> ''")
    List<String> findDistinctNonEmptyLocations();

    @Query("SELECT b FROM Book b WHERE b.category = :category AND (" +
           "LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(b.author) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Book> findByCategoryAndKeyword(@Param("category") String category,
                                        @Param("keyword") String keyword,
                                        Pageable pageable);

    @Query("SELECT DISTINCT b.category FROM Book b WHERE b.category IS NOT NULL AND TRIM(b.category) <> '' ORDER BY b.category")
    List<String> findDistinctCategories();
}

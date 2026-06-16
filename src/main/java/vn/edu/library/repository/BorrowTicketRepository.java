package vn.edu.library.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.library.model.BorrowTicket;
import vn.edu.library.model.Reader;
import vn.edu.library.model.Book;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface BorrowTicketRepository extends JpaRepository<BorrowTicket, Long> {
    Optional<BorrowTicket> findByBorrowTicketId(String borrowTicketId);

    @Query("SELECT bt FROM BorrowTicket bt JOIN FETCH bt.reader JOIN FETCH bt.book " +
           "WHERE bt.reader = :reader ORDER BY bt.borrowDate DESC")
    List<BorrowTicket> findByReader(@Param("reader") Reader reader);

    List<BorrowTicket> findByReaderAndStatus(Reader reader, BorrowTicket.BorrowStatus status);

    @Query("SELECT bt FROM BorrowTicket bt JOIN FETCH bt.reader JOIN FETCH bt.book " +
           "WHERE bt.status = :status ORDER BY bt.borrowDate DESC")
    List<BorrowTicket> findByStatus(@Param("status") BorrowTicket.BorrowStatus status);

    @Query(value = "SELECT bt FROM BorrowTicket bt JOIN FETCH bt.reader JOIN FETCH bt.book ORDER BY bt.borrowDate DESC",
           countQuery = "SELECT COUNT(bt) FROM BorrowTicket bt")
    Page<BorrowTicket> findAllWithDetails(Pageable pageable);

    @Query("SELECT bt FROM BorrowTicket bt WHERE bt.reader.id = :readerId")
    List<BorrowTicket> findByReaderId(@Param("readerId") Long readerId);

    @Query("SELECT bt FROM BorrowTicket bt JOIN FETCH bt.reader JOIN FETCH bt.book " +
           "WHERE (:keyword IS NULL OR LOWER(bt.reader.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(bt.book.title) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<BorrowTicket> searchBorrowTickets(@Param("keyword") String keyword, Pageable pageable);

    boolean existsByBookAndStatus(Book book, BorrowTicket.BorrowStatus status);

    boolean existsByBookAndStatusIn(Book book, Collection<BorrowTicket.BorrowStatus> statuses);

    @Query("SELECT COUNT(bt) FROM BorrowTicket bt WHERE bt.reader.id = :readerId AND bt.status = 'BORROWING'")
    long countActiveBorrowsByReader(@Param("readerId") Long readerId);
}

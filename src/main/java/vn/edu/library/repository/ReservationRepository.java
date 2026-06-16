package vn.edu.library.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.library.model.Reservation;
import vn.edu.library.model.Reader;
import vn.edu.library.model.Book;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    Optional<Reservation> findByReservationId(String reservationId);

    @Query("SELECT r FROM Reservation r JOIN FETCH r.reader JOIN FETCH r.book " +
           "WHERE r.reader = :reader ORDER BY r.createdAt DESC")
    List<Reservation> findByReader(@Param("reader") Reader reader);

    List<Reservation> findByStatus(Reservation.ReservationStatus status);

    
    @Query(value = "SELECT r FROM Reservation r JOIN FETCH r.reader JOIN FETCH r.book ORDER BY r.createdAt DESC",
           countQuery = "SELECT COUNT(r) FROM Reservation r")
    Page<Reservation> findAllWithDetails(Pageable pageable);

    
    @Query("SELECT r FROM Reservation r JOIN FETCH r.reader JOIN FETCH r.book " +
           "WHERE LOWER(r.reader.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(r.book.title) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "ORDER BY r.createdAt DESC")
    List<Reservation> searchWithDetails(@Param("keyword") String keyword);

    @Query("SELECT r FROM Reservation r JOIN FETCH r.reader JOIN FETCH r.book " +
           "WHERE r.status = :status ORDER BY r.createdAt DESC")
    List<Reservation> findByStatusWithDetails(@Param("status") Reservation.ReservationStatus status);

    @Query("SELECT r FROM Reservation r WHERE r.reader.id = :readerId AND r.book.id = :bookId " +
           "AND r.status IN :statuses")
    Optional<Reservation> findActiveReservationByReaderAndBook(
            @Param("readerId") Long readerId,
            @Param("bookId") Long bookId,
            @Param("statuses") Collection<Reservation.ReservationStatus> statuses);

    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.reader.id = :readerId AND r.status IN :statuses")
    long countActiveReservationsByReader(
            @Param("readerId") Long readerId,
            @Param("statuses") Collection<Reservation.ReservationStatus> statuses);

    List<Reservation> findByReaderAndStatus(Reader reader, Reservation.ReservationStatus status);
    List<Reservation> findByBookAndStatus(Book book, Reservation.ReservationStatus status);
    boolean existsByBookAndStatusIn(Book book, Collection<Reservation.ReservationStatus> statuses);
}

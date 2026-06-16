package vn.edu.library.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.library.model.Penalty;
import vn.edu.library.model.Reader;
import java.util.List;
import java.util.Optional;

public interface PenaltyRepository extends JpaRepository<Penalty, Long> {
    Optional<Penalty> findByPenaltyId(String penaltyId);
    Optional<Penalty> findByBorrowTicket_Id(Long borrowTicketId);
    boolean existsByBorrowTicket_Id(Long borrowTicketId);
    List<Penalty> findByReader(Reader reader);
    List<Penalty> findByStatus(Penalty.PenaltyStatus status);
    List<Penalty> findByReaderAndStatus(Reader reader, Penalty.PenaltyStatus status);

    @Query("SELECT p FROM Penalty p JOIN FETCH p.reader WHERE " +
           "(:keyword IS NULL OR LOWER(p.reader.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(p.penaltyId) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Penalty> searchPenalties(@Param("keyword") String keyword, Pageable pageable);

    @Query("SELECT SUM(p.totalFine) FROM Penalty p WHERE p.reader.id = :readerId AND p.status = 'UNPAID'")
    Double sumUnpaidFinesByReader(@Param("readerId") Long readerId);
}

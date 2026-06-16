package vn.edu.library.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.library.model.Waitlist;

import java.util.Collection;
import java.util.Optional;

public interface WaitlistRepository extends JpaRepository<Waitlist, Long> {

    boolean existsByReaderIdAndBookIdAndStatusIn(Long readerId,
                                                 Long bookId,
                                                 Collection<Waitlist.WaitlistStatus> statuses);

    long countByReaderIdAndStatusIn(Long readerId,
                                    Collection<Waitlist.WaitlistStatus> statuses);

    long countByBookIdAndStatusIn(Long bookId,
                                  Collection<Waitlist.WaitlistStatus> statuses);

    Optional<Waitlist> findFirstByReaderIdAndBookIdAndStatusInOrderByCreatedAtDesc(Long readerId,
                                                                                     Long bookId,
                                                                                     Collection<Waitlist.WaitlistStatus> statuses);
}

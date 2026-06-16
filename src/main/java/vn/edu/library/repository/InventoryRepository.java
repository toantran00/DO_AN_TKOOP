package vn.edu.library.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.library.model.Inventory;
import vn.edu.library.model.InventorySession;
import vn.edu.library.model.Book;
import java.util.List;
import java.util.Optional;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    Optional<Inventory> findByInventoryId(String inventoryId);
    List<Inventory> findBySession(InventorySession session);
    List<Inventory> findBySessionAndCheckStatus(InventorySession session, Inventory.CheckStatus status);
    Optional<Inventory> findBySessionAndBook(InventorySession session, Book book);

    @Query("SELECT i.book FROM Inventory i WHERE i.session.id = :sessionId")
    List<Book> findCheckedBooksBySession(@Param("sessionId") Long sessionId);
}

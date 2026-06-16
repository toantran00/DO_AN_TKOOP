package vn.edu.library.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.library.model.InventorySession;
import java.util.List;
import java.util.Optional;

public interface InventorySessionRepository extends JpaRepository<InventorySession, Long> {
    Optional<InventorySession> findBySessionId(String sessionId);
    List<InventorySession> findByStatus(InventorySession.SessionStatus status);
    List<InventorySession> findByOrderByCreatedAtDesc();
}

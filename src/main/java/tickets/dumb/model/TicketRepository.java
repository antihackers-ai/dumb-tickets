package tickets.dumb.model;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findByOwnerOrderByEventStartsAtAscIdAsc(User owner);

    Optional<Ticket> findByCode(String code);

    long countByTier(PriceTier tier);

    List<Ticket> findByOwnerAndOrderNumber(User owner, String orderNumber);
}

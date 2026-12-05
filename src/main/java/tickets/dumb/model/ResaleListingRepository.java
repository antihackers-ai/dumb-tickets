package tickets.dumb.model;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResaleListingRepository extends JpaRepository<ResaleListing, Long> {

    List<ResaleListing> findByTicketEventAndActiveTrueOrderByPriceAsc(Event event);

    List<ResaleListing> findBySellerOrderByListedAtDesc(User seller);

    List<ResaleListing> findTop8ByActiveTrueOrderByListedAtDesc();

    Optional<ResaleListing> findByTicketAndActiveTrue(Ticket ticket);
}

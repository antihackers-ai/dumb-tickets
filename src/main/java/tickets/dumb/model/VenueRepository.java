package tickets.dumb.model;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VenueRepository extends JpaRepository<Venue, Long> {

    Optional<Venue> findBySlug(String slug);

    List<Venue> findAllByOrderByCapacityDesc();

    List<Venue> findByCityOrderByCapacityDesc(String city);
}

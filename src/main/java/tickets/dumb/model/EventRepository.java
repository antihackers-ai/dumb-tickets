package tickets.dumb.model;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventRepository extends JpaRepository<Event, Long> {

    Optional<Event> findBySlug(String slug);

    List<Event> findAllByOrderByStartsAtAsc();

    List<Event> findByArtistOrderByStartsAtAsc(Artist artist);

    List<Event> findByVenueOrderByStartsAtAsc(Venue venue);
}

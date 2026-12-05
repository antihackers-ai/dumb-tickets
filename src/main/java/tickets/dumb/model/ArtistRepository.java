package tickets.dumb.model;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ArtistRepository extends JpaRepository<Artist, Long> {

    Optional<Artist> findBySlug(String slug);

    List<Artist> findByCategoryOrderByFollowersDesc(Category category);

    List<Artist> findAllByOrderByFollowersDesc();
}

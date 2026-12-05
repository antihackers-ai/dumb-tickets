package tickets.dumb.web;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import tickets.dumb.LiveFlaws;
import tickets.dumb.model.Artist;
import tickets.dumb.model.ArtistRepository;
import tickets.dumb.model.Category;
import tickets.dumb.model.City;
import tickets.dumb.model.User;

@ControllerAdvice
public class GlobalModel {

    private final SessionUser sessionUser;
    private final LiveFlaws liveFlaws;
    private final ArtistRepository artistRepository;

    public GlobalModel(SessionUser sessionUser, LiveFlaws liveFlaws, ArtistRepository artistRepository) {
        this.sessionUser = sessionUser;
        this.liveFlaws = liveFlaws;
        this.artistRepository = artistRepository;
    }

    @ModelAttribute("currentUser")
    public User currentUser(HttpSession session) {
        return sessionUser.current(session);
    }

    @ModelAttribute("categories")
    public Category[] categories() {
        return Category.values();
    }

    @ModelAttribute("allCities")
    public List<City> allCities() {
        return City.ALL;
    }

    @ModelAttribute("megaMenu")
    public Map<Category, MegaMenuColumn> megaMenu() {
        Map<Category, MegaMenuColumn> menu = new LinkedHashMap<>();
        for (Category category : Category.values()) {
            List<Artist> artists = artistRepository.findByCategoryOrderByFollowersDesc(category);
            List<String> genres = artists.stream().map(Artist::getGenre).distinct().collect(Collectors.toList());
            menu.put(category, new MegaMenuColumn(genres, artists.stream().limit(6).collect(Collectors.toList())));
        }
        return menu;
    }

    @ModelAttribute("liveFlaws")
    public boolean liveFlaws() {
        return liveFlaws.isEnabled();
    }

    @ModelAttribute("currentPath")
    public String currentPath(HttpServletRequest request) {
        return request.getRequestURI();
    }

    public static class MegaMenuColumn {
        private final List<String> genres;
        private final List<Artist> artists;

        MegaMenuColumn(List<String> genres, List<Artist> artists) {
            this.genres = genres;
            this.artists = artists;
        }

        public List<String> getGenres() {
            return genres;
        }

        public List<Artist> getArtists() {
            return artists;
        }
    }
}

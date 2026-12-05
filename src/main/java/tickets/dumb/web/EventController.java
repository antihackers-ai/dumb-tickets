package tickets.dumb.web;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import tickets.dumb.model.Artist;
import tickets.dumb.model.ArtistRepository;
import tickets.dumb.model.Category;
import tickets.dumb.model.City;
import tickets.dumb.model.Event;
import tickets.dumb.model.EventRepository;
import tickets.dumb.model.ResaleListingRepository;
import tickets.dumb.model.VenueRepository;

@Controller
public class EventController {

    private final EventRepository eventRepository;
    private final ArtistRepository artistRepository;
    private final VenueRepository venueRepository;
    private final ResaleListingRepository resaleListingRepository;

    public EventController(EventRepository eventRepository, ArtistRepository artistRepository, VenueRepository venueRepository,
                           ResaleListingRepository resaleListingRepository) {
        this.eventRepository = eventRepository;
        this.artistRepository = artistRepository;
        this.venueRepository = venueRepository;
        this.resaleListingRepository = resaleListingRepository;
    }

    List<Event> onSaleEvents() {
        return eventRepository.findAllByOrderByStartsAtAsc().stream().filter(Event::isOnSale).collect(Collectors.toList());
    }

    @GetMapping("/")
    public String home(Model model) {
        List<Event> events = onSaleEvents();
        List<Event> featured = events.stream().filter(Event::isFeatured)
                .sorted(Comparator.comparing((Event event) -> event.getCategory().ordinal()).thenComparing(Event::getStartsAt))
                .collect(Collectors.toList());
        model.addAttribute("heroSlides", featured.subList(0, Math.min(5, featured.size())));
        model.addAttribute("trending", events.stream()
                .filter(event -> event.getPhotoKey() == null)
                .sorted(Comparator.comparing((Event event) -> event.getArtist() == null ? 0 : -event.getArtist().getFollowers()))
                .limit(8).collect(Collectors.toList()));
        model.addAttribute("nearby", events.stream().filter(event -> event.getRegion().equals("WA") || event.getRegion().equals("OR"))
                .limit(4).collect(Collectors.toList()));
        model.addAttribute("comingUp", events.stream().limit(6).collect(Collectors.toList()));
        model.addAttribute("topArtists", artistRepository.findAllByOrderByFollowersDesc().stream()
                .filter(Artist::isPortrait).limit(8).collect(Collectors.toList()));
        model.addAttribute("homeCities", City.ALL.subList(0, 6));
        model.addAttribute("homeVenues", venueRepository.findAllByOrderByCapacityDesc().stream().limit(4).collect(Collectors.toList()));
        model.addAttribute("resaleDeals", resaleListingRepository.findTop8ByActiveTrueOrderByListedAtDesc().stream()
                .filter(distinctBy(listing -> listing.getTicket().getEvent().getId())).limit(4).collect(Collectors.toList()));
        model.addAttribute("theaterPicks", events.stream().filter(event -> event.getCategory() == Category.THEATER)
                .filter(event -> event.getPhotoKey() == null).limit(4).collect(Collectors.toList()));
        model.addAttribute("categoryCovers", List.of(
                cover(events, Category.CONCERTS), cover(events, Category.SPORTS),
                cover(events, Category.THEATER), cover(events, Category.COMEDY), cover(events, Category.FAMILY)));
        return "home";
    }

    private static <T> java.util.function.Predicate<T> distinctBy(java.util.function.Function<T, Object> key) {
        java.util.Set<Object> seen = new java.util.HashSet<>();
        return item -> seen.add(key.apply(item));
    }

    private static CategoryCover cover(List<Event> events, Category category) {
        long count = events.stream().filter(event -> event.getCategory() == category).count();
        return new CategoryCover(category, "/images/photos/category-" + category.getSlug() + ".jpg", count);
    }

    public static class CategoryCover {
        private final Category category;
        private final String photo;
        private final long count;

        CategoryCover(Category category, String photo, long count) {
            this.category = category;
            this.photo = photo;
            this.count = count;
        }

        public Category getCategory() {
            return category;
        }

        public String getPhoto() {
            return photo;
        }

        public long getCount() {
            return count;
        }
    }

    @GetMapping("/discover")
    public String discover(@RequestParam(required = false) String query,
                           @RequestParam(required = false) String category,
                           @RequestParam(required = false) String city,
                           @RequestParam(required = false) String when,
                           Model model) {
        Category selectedCategory = category == null ? null : Category.fromSlug(category);
        String normalizedQuery = query == null ? "" : query.trim().toLowerCase(Locale.US);
        List<Event> results = onSaleEvents().stream()
                .filter(event -> selectedCategory == null || event.getCategory() == selectedCategory)
                .filter(event -> city == null || city.isBlank() || event.getCity().equalsIgnoreCase(city))
                .filter(event -> normalizedQuery.isEmpty()
                        || (event.getTitle() + " " + event.getPerformer() + " " + event.getVenueName() + " " + event.getCity() + " " + event.getGenre())
                        .toLowerCase(Locale.US).contains(normalizedQuery))
                .filter(event -> withinWindow(event, when))
                .collect(Collectors.toList());
        model.addAttribute("results", results);
        model.addAttribute("query", query == null ? "" : query);
        model.addAttribute("selectedCategory", selectedCategory);
        model.addAttribute("selectedCity", city == null ? "" : city);
        model.addAttribute("selectedWhen", when == null ? "" : when);
        model.addAttribute("cities", onSaleEvents().stream().map(Event::getCity).distinct().sorted().collect(Collectors.toList()));
        model.addAttribute("matchingArtists", normalizedQuery.isEmpty() ? List.of() : artistRepository.findAllByOrderByFollowersDesc().stream()
                .filter(artist -> artist.getName().toLowerCase(Locale.US).contains(normalizedQuery)).limit(4).collect(Collectors.toList()));
        return "discover";
    }

    static boolean withinWindow(Event event, String when) {
        if (when == null || when.isBlank()) {
            return true;
        }
        LocalDate today = LocalDate.now();
        LocalDate eventDate = event.getStartsAt().toLocalDate();
        if (when.equals("week")) {
            return eventDate.isBefore(today.plusDays(8));
        }
        if (when.equals("month")) {
            return eventDate.isBefore(today.plusDays(31));
        }
        return true;
    }

    @GetMapping("/events/{slug}")
    public String event(@PathVariable String slug, Model model) {
        Event event = eventRepository.findBySlug(slug)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("event", event);
        model.addAttribute("offers", tickets.dumb.model.SeatOffer.forEvent(event));
        model.addAttribute("maxPrice", event.getTiers().stream().map(tier -> tier.getPrice().add(tier.getServiceFee()))
                .max(java.math.BigDecimal::compareTo).orElse(java.math.BigDecimal.TEN).setScale(0, java.math.RoundingMode.UP));
        model.addAttribute("resale", resaleListingRepository.findByTicketEventAndActiveTrueOrderByPriceAsc(event));
        model.addAttribute("otherDates", event.getArtist() == null ? List.of() : eventRepository.findByArtistOrderByStartsAtAsc(event.getArtist()).stream()
                .filter(Event::isOnSale).filter(other -> !other.getId().equals(event.getId())).collect(Collectors.toList()));
        model.addAttribute("related", onSaleEvents().stream()
                .filter(other -> other.getCategory() == event.getCategory() && other.getArtist() != event.getArtist())
                .filter(distinctBy(other -> other.getArtist() == null ? other.getId() : other.getArtist().getId()))
                .limit(4).collect(Collectors.toList()));
        return "event";
    }
}

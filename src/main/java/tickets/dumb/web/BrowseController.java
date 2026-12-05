package tickets.dumb.web;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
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
import tickets.dumb.model.Venue;
import tickets.dumb.model.VenueRepository;

@Controller
public class BrowseController {

    private final EventRepository eventRepository;
    private final ArtistRepository artistRepository;
    private final VenueRepository venueRepository;

    public BrowseController(EventRepository eventRepository, ArtistRepository artistRepository, VenueRepository venueRepository) {
        this.eventRepository = eventRepository;
        this.artistRepository = artistRepository;
        this.venueRepository = venueRepository;
    }

    private List<Event> onSaleEvents() {
        return eventRepository.findAllByOrderByStartsAtAsc().stream().filter(Event::isOnSale).collect(Collectors.toList());
    }

    @GetMapping("/category/{slug}")
    public String category(@PathVariable String slug, @RequestParam(required = false) String genre,
                           @RequestParam(required = false) String city, Model model) {
        Category category = Category.fromSlug(slug);
        if (category == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        List<Event> categoryEvents = onSaleEvents().stream().filter(event -> event.getCategory() == category).collect(Collectors.toList());
        List<Event> filtered = categoryEvents.stream()
                .filter(event -> genre == null || genre.isBlank() || event.getGenre().equalsIgnoreCase(genre))
                .filter(event -> city == null || city.isBlank() || event.getCitySlug().equals(city))
                .collect(Collectors.toList());
        model.addAttribute("category", category);
        model.addAttribute("selectedGenre", genre == null ? "" : genre);
        model.addAttribute("selectedCity", city == null ? "" : city);
        model.addAttribute("genres", categoryEvents.stream().map(Event::getGenre).distinct().sorted().collect(Collectors.toList()));
        model.addAttribute("featured", categoryEvents.stream().filter(event -> event.getPhotoKey() == null).limit(4).collect(Collectors.toList()));
        model.addAttribute("events", filtered);
        model.addAttribute("artists", artistRepository.findByCategoryOrderByFollowersDesc(category));
        model.addAttribute("venues", categoryEvents.stream().map(Event::getVenue).distinct()
                .sorted(Comparator.comparing(Venue::getCapacity).reversed()).limit(4).collect(Collectors.toList()));
        model.addAttribute("categoryCities", categoryEvents.stream().map(Event::getCity).distinct().sorted().collect(Collectors.toList()));
        return "category";
    }

    @GetMapping("/cities")
    public String cities(Model model) {
        Map<String, Long> counts = onSaleEvents().stream().collect(Collectors.groupingBy(Event::getCitySlug, Collectors.counting()));
        model.addAttribute("cityCounts", counts);
        return "cities";
    }

    @GetMapping("/cities/{slug}")
    public String city(@PathVariable String slug, @RequestParam(required = false) String category, Model model) {
        City city = City.find(slug);
        if (city == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        Category selectedCategory = category == null ? null : Category.fromSlug(category);
        List<Event> cityEvents = onSaleEvents().stream().filter(event -> event.getCitySlug().equals(slug)).collect(Collectors.toList());
        model.addAttribute("city", city);
        model.addAttribute("selectedCategory", selectedCategory);
        model.addAttribute("events", cityEvents.stream()
                .filter(event -> selectedCategory == null || event.getCategory() == selectedCategory).collect(Collectors.toList()));
        model.addAttribute("eventCount", cityEvents.size());
        model.addAttribute("venues", venueRepository.findByCityOrderByCapacityDesc(city.getName()));
        model.addAttribute("otherCities", City.ALL.stream().filter(other -> !other.getSlug().equals(slug)).limit(5).collect(Collectors.toList()));
        return "city";
    }

    @GetMapping("/artists/{slug}")
    public String artist(@PathVariable String slug, Model model) {
        Artist artist = artistRepository.findBySlug(slug).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        List<Event> dates = eventRepository.findByArtistOrderByStartsAtAsc(artist).stream().filter(Event::isOnSale).collect(Collectors.toList());
        model.addAttribute("artist", artist);
        model.addAttribute("dates", dates);
        model.addAttribute("coverPhoto", dates.isEmpty() ? artist.getPhoto() : dates.get(0).getPhoto());
        model.addAttribute("similar", artistRepository.findByCategoryOrderByFollowersDesc(artist.getCategory()).stream()
                .filter(other -> !other.getId().equals(artist.getId())).limit(4).collect(Collectors.toList()));
        return "artist";
    }

    @GetMapping("/venues")
    public String venues(Model model) {
        List<Venue> venues = venueRepository.findAllByOrderByCapacityDesc();
        Map<Long, Long> counts = onSaleEvents().stream().filter(event -> event.getVenue() != null)
                .collect(Collectors.groupingBy(event -> event.getVenue().getId(), Collectors.counting()));
        model.addAttribute("venues", venues);
        model.addAttribute("venueCounts", counts);
        return "venues";
    }

    @GetMapping("/venues/{slug}")
    public String venue(@PathVariable String slug, Model model) {
        Venue venue = venueRepository.findBySlug(slug).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("venue", venue);
        model.addAttribute("events", eventRepository.findByVenueOrderByStartsAtAsc(venue).stream().filter(Event::isOnSale).collect(Collectors.toList()));
        model.addAttribute("nearbyVenues", venueRepository.findAllByOrderByCapacityDesc().stream()
                .filter(other -> !other.getId().equals(venue.getId()))
                .sorted(Comparator.comparing((Venue other) -> other.getCity().equals(venue.getCity()) ? 0 : 1))
                .limit(3).collect(Collectors.toList()));
        return "venue";
    }
}

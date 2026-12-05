package tickets.dumb.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OrderBy;

@Entity
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String slug;

    private String title;

    private String performer;

    private String subtitle;

    @Enumerated(EnumType.STRING)
    private Category category;

    private String genre;

    private String venueName;

    private String city;

    private String region;

    private LocalDateTime startsAt;

    private LocalDateTime onSaleAt;

    @Column(length = 2000)
    private String description;

    private boolean featured;

    private String badge;

    private String photoKey;

    @ManyToOne
    private Artist artist;

    @ManyToOne
    private Venue venue;

    @OneToMany(mappedBy = "event", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @OrderBy("price DESC")
    private List<PriceTier> tiers = new ArrayList<>();

    public Event() {
    }

    public boolean isOnSale() {
        return onSaleAt == null || !onSaleAt.isAfter(LocalDateTime.now());
    }

    public BigDecimal getLowestPrice() {
        return tiers.stream().map(PriceTier::getPrice).min(Comparator.naturalOrder()).orElse(BigDecimal.ZERO);
    }

    // Maps the four drawn seat-map zones (front, floor, lower ring, upper ring) onto this event's tiers.
    public List<PriceTier> getSeatZoneTiers() {
        if (tiers.size() >= 4) {
            return tiers.subList(0, 4);
        }
        if (tiers.size() == 3) {
            return List.of(tiers.get(0), tiers.get(1), tiers.get(1), tiers.get(2));
        }
        PriceTier only = tiers.get(0);
        return List.of(only, only, only, only);
    }

    public int getTicketsRemaining() {
        return tiers.stream().mapToInt(PriceTier::getRemaining).sum();
    }

    public String getPhoto() {
        return "/images/photos/event-" + (photoKey != null ? photoKey : slug) + ".jpg";
    }

    public String getMonthLabel() {
        return startsAt.format(DateTimeFormatter.ofPattern("MMM", Locale.US)).toUpperCase(Locale.US);
    }

    public String getDayLabel() {
        return String.valueOf(startsAt.getDayOfMonth());
    }

    public String getWeekdayLabel() {
        return startsAt.format(DateTimeFormatter.ofPattern("EEE", Locale.US)).toUpperCase(Locale.US);
    }

    public String getTimeLabel() {
        return startsAt.format(DateTimeFormatter.ofPattern("h:mm a", Locale.US));
    }

    public String getLongDateLabel() {
        return startsAt.format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.US));
    }

    public String getOnSaleLabel() {
        return onSaleAt == null ? "" : onSaleAt.format(DateTimeFormatter.ofPattern("EEE, MMM d 'at' h:mm a", Locale.US));
    }

    public String getLocationLabel() {
        return city + ", " + region;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getPerformer() {
        return performer;
    }

    public void setPerformer(String performer) {
        this.performer = performer;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public void setSubtitle(String subtitle) {
        this.subtitle = subtitle;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public String getVenueName() {
        return venueName;
    }

    public void setVenueName(String venueName) {
        this.venueName = venueName;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public LocalDateTime getStartsAt() {
        return startsAt;
    }

    public void setStartsAt(LocalDateTime startsAt) {
        this.startsAt = startsAt;
    }

    public LocalDateTime getOnSaleAt() {
        return onSaleAt;
    }

    public void setOnSaleAt(LocalDateTime onSaleAt) {
        this.onSaleAt = onSaleAt;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isFeatured() {
        return featured;
    }

    public void setFeatured(boolean featured) {
        this.featured = featured;
    }

    public String getBadge() {
        return badge;
    }

    public void setBadge(String badge) {
        this.badge = badge;
    }

    public Artist getArtist() {
        return artist;
    }

    public void setArtist(Artist artist) {
        this.artist = artist;
    }

    public Venue getVenue() {
        return venue;
    }

    public void setVenue(Venue venue) {
        this.venue = venue;
    }

    public String getCitySlug() {
        return City.slugFor(city);
    }

    public String getPhotoKey() {
        return photoKey;
    }

    public void setPhotoKey(String photoKey) {
        this.photoKey = photoKey;
    }

    public List<PriceTier> getTiers() {
        return tiers;
    }

    public void setTiers(List<PriceTier> tiers) {
        this.tiers = tiers;
    }

    public void addTier(PriceTier tier) {
        tier.setEvent(this);
        tiers.add(tier);
    }
}

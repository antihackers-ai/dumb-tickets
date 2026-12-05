package tickets.dumb.model;

import java.text.NumberFormat;
import java.util.Locale;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

@Entity
public class Venue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String slug;

    private String name;

    private String city;

    private String region;

    private String address;

    private int capacity;

    private String kind;

    @Column(length = 2000)
    private String about;

    public Venue() {
    }

    public Venue(String slug, String name, String city, String region, String address, int capacity, String kind, String about) {
        this.slug = slug;
        this.name = name;
        this.city = city;
        this.region = region;
        this.address = address;
        this.capacity = capacity;
        this.kind = kind;
        this.about = about;
    }

    public String getPhoto() {
        return "/images/photos/venue-" + slug + ".jpg";
    }

    public String getCitySlug() {
        return City.slugFor(city);
    }

    public String getCapacityLabel() {
        return NumberFormat.getIntegerInstance(Locale.US).format(capacity);
    }

    public Long getId() {
        return id;
    }

    public String getSlug() {
        return slug;
    }

    public String getName() {
        return name;
    }

    public String getCity() {
        return city;
    }

    public String getRegion() {
        return region;
    }

    public String getAddress() {
        return address;
    }

    public int getCapacity() {
        return capacity;
    }

    public String getKind() {
        return kind;
    }

    public String getAbout() {
        return about;
    }
}

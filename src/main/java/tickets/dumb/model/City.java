package tickets.dumb.model;

import java.util.List;
import java.util.Locale;

public class City {

    public static final List<City> ALL = List.of(
            new City("Seattle", "WA", "Rain, ferries and the loudest arena crowds in the West."),
            new City("Portland", "OR", "Bridges, basketball and a very supportive possum fan base."),
            new City("San Diego", "CA", "Sunset shows on the water, all year round."),
            new City("Denver", "CO", "Mountain views from the amphitheater, snow at the stadium."),
            new City("Austin", "TX", "Live music every night of the week."),
            new City("Chicago", "IL", "Clubs, comedy and an improv scene that overthinks everything."),
            new City("Minneapolis", "MN", "Hockey country, best enjoyed with a warm coat."),
            new City("Boston", "MA", "Historic halls, symphonies and shortened Shakespeare."),
            new City("New York", "NY", "The theater district, open eight shows a week."),
            new City("Miami", "FL", "Night matches, palm trees and humidity."));

    private final String name;
    private final String region;
    private final String tagline;

    public City(String name, String region, String tagline) {
        this.name = name;
        this.region = region;
        this.tagline = tagline;
    }

    public static String slugFor(String name) {
        return name.toLowerCase(Locale.US).replace(' ', '-');
    }

    public static City find(String slug) {
        return ALL.stream().filter(city -> city.getSlug().equals(slug)).findFirst().orElse(null);
    }

    public String getSlug() {
        return slugFor(name);
    }

    public String getPhoto() {
        return "/images/photos/city-" + getSlug() + ".jpg";
    }

    public String getName() {
        return name;
    }

    public String getRegion() {
        return region;
    }

    public String getTagline() {
        return tagline;
    }
}

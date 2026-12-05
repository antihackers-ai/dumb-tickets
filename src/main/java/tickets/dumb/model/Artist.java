package tickets.dumb.model;

import java.text.NumberFormat;
import java.util.Locale;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

@Entity
public class Artist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String slug;

    private String name;

    @Enumerated(EnumType.STRING)
    private Category category;

    private String genre;

    private String hometown;

    @Column(length = 2000)
    private String biography;

    private int followers;

    private String photo;

    public Artist() {
    }

    public Artist(String slug, String name, Category category, String genre, String hometown, String biography, int followers, String photo) {
        this.slug = slug;
        this.name = name;
        this.category = category;
        this.genre = genre;
        this.hometown = hometown;
        this.biography = biography;
        this.followers = followers;
        this.photo = photo;
    }

    public boolean isPortrait() {
        return photo != null && photo.contains("/artist-");
    }

    public String getFollowersLabel() {
        return NumberFormat.getIntegerInstance(Locale.US).format(followers);
    }

    public String getKindLabel() {
        switch (category) {
            case SPORTS:
                return "Team";
            case THEATER:
                return "Production";
            default:
                return "Artist";
        }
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

    public Category getCategory() {
        return category;
    }

    public String getGenre() {
        return genre;
    }

    public String getHometown() {
        return hometown;
    }

    public String getBiography() {
        return biography;
    }

    public int getFollowers() {
        return followers;
    }

    public String getPhoto() {
        return photo;
    }
}

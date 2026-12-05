package tickets.dumb.model;

public enum Category {
    CONCERTS("Concerts", "concerts", "Concert"),
    SPORTS("Sports", "sports", "Sports"),
    THEATER("Arts & Theater", "theater", "Arts & Theater"),
    COMEDY("Comedy", "comedy", "Comedy"),
    FAMILY("Family", "family", "Family");

    private final String label;
    private final String slug;
    private final String singular;

    Category(String label, String slug, String singular) {
        this.label = label;
        this.slug = slug;
        this.singular = singular;
    }

    public String getSingular() {
        return singular;
    }

    public String getLabel() {
        return label;
    }

    public String getSlug() {
        return slug;
    }

    public static Category fromSlug(String slug) {
        for (Category category : values()) {
            if (category.slug.equalsIgnoreCase(slug)) {
                return category;
            }
        }
        return null;
    }
}

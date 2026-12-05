package tickets.dumb.model;

import java.math.BigDecimal;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToOne;

@Entity
public class PriceTier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Event event;

    private String name;

    private String sectionPrefix;

    private String perks;

    private BigDecimal price;

    private int remaining;

    public PriceTier() {
    }

    public PriceTier(String name, String sectionPrefix, String perks, BigDecimal price, int remaining) {
        this.name = name;
        this.sectionPrefix = sectionPrefix;
        this.perks = perks;
        this.price = price;
        this.remaining = remaining;
    }

    public BigDecimal getServiceFee() {
        return price.multiply(new BigDecimal("0.18")).setScale(2, java.math.RoundingMode.HALF_UP);
    }

    public Long getId() {
        return id;
    }

    public Event getEvent() {
        return event;
    }

    public void setEvent(Event event) {
        this.event = event;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSectionPrefix() {
        return sectionPrefix;
    }

    public void setSectionPrefix(String sectionPrefix) {
        this.sectionPrefix = sectionPrefix;
    }

    public String getPerks() {
        return perks;
    }

    public void setPerks(String perks) {
        this.perks = perks;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public int getRemaining() {
        return remaining;
    }

    public void setRemaining(int remaining) {
        this.remaining = remaining;
    }
}

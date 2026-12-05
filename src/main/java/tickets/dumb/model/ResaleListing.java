package tickets.dumb.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToOne;

@Entity
public class ResaleListing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Ticket ticket;

    @ManyToOne
    private User seller;

    private BigDecimal price;

    private boolean active = true;

    private LocalDateTime listedAt;

    public ResaleListing() {
    }

    public ResaleListing(Ticket ticket, User seller, BigDecimal price) {
        this.ticket = ticket;
        this.seller = seller;
        this.price = price;
        this.listedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Ticket getTicket() {
        return ticket;
    }

    public User getSeller() {
        return seller;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public LocalDateTime getListedAt() {
        return listedAt;
    }
}

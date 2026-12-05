package tickets.dumb.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToOne;

@Entity
public class TransferRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Ticket ticket;

    @ManyToOne
    private User sender;

    @ManyToOne
    private User recipient;

    private LocalDateTime transferredAt;

    public TransferRecord() {
    }

    public TransferRecord(Ticket ticket, User sender, User recipient) {
        this.ticket = ticket;
        this.sender = sender;
        this.recipient = recipient;
        this.transferredAt = LocalDateTime.now();
    }

    public String getTransferredLabel() {
        return transferredAt.format(DateTimeFormatter.ofPattern("MMM d, yyyy 'at' h:mm a", Locale.US));
    }

    public Long getId() {
        return id;
    }

    public Ticket getTicket() {
        return ticket;
    }

    public User getSender() {
        return sender;
    }

    public User getRecipient() {
        return recipient;
    }

    public LocalDateTime getTransferredAt() {
        return transferredAt;
    }
}

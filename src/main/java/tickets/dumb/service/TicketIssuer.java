package tickets.dumb.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tickets.dumb.model.PriceTier;
import tickets.dumb.model.Ticket;
import tickets.dumb.model.TicketRepository;
import tickets.dumb.model.User;

@Service
public class TicketIssuer {

    private static final String ROWS = "ABCDEFGHJKLMNPQRSTUVW";

    private final TicketRepository ticketRepository;

    public TicketIssuer(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    @Transactional
    public List<Ticket> issue(PriceTier tier, User owner, int quantity, String orderNumber) {
        List<Ticket> issued = new ArrayList<>();
        long alreadySold = ticketRepository.countByTier(tier);
        String section = sectionFor(tier);
        for (int index = 0; index < quantity; index++) {
            long seatIndex = alreadySold + index;
            Ticket ticket = new Ticket();
            ticket.setEvent(tier.getEvent());
            ticket.setTier(tier);
            ticket.setOwner(owner);
            ticket.setHolderName(owner.getDisplayName());
            ticket.setSection(section);
            ticket.setSeatRow(String.valueOf(ROWS.charAt((int) (seatIndex / 20) % ROWS.length())));
            ticket.setSeatNumber((int) (seatIndex % 20) + 1);
            ticket.setOrderNumber(orderNumber);
            ticket.setPurchasedAt(LocalDateTime.now());
            ticket = ticketRepository.save(ticket);
            ticket.setCode(codeFor(ticket.getId()));
            issued.add(ticketRepository.save(ticket));
        }
        return issued;
    }

    public String codeFor(long ticketId) {
        return "DT" + (100000 + ticketId);
    }

    public String newOrderNumber() {
        return "DTO-" + ThreadLocalRandom.current().nextInt(10000000, 99999999);
    }

    private String sectionFor(PriceTier tier) {
        String prefix = tier.getSectionPrefix();
        if (prefix.chars().allMatch(Character::isDigit)) {
            return String.valueOf(Integer.parseInt(prefix) + (int) (tier.getId() % 7));
        }
        return prefix;
    }
}

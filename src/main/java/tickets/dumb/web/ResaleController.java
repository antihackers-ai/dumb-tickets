package tickets.dumb.web;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;
import javax.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import tickets.dumb.model.ResaleListing;
import tickets.dumb.model.ResaleListingRepository;
import tickets.dumb.model.Ticket;
import tickets.dumb.model.TicketRepository;
import tickets.dumb.model.User;
import tickets.dumb.service.PaymentGateway;

@Controller
public class ResaleController {

    private final TicketRepository ticketRepository;
    private final ResaleListingRepository resaleListingRepository;
    private final PaymentGateway paymentGateway;
    private final SessionUser sessionUser;

    public ResaleController(TicketRepository ticketRepository, ResaleListingRepository resaleListingRepository,
                            PaymentGateway paymentGateway, SessionUser sessionUser) {
        this.ticketRepository = ticketRepository;
        this.resaleListingRepository = resaleListingRepository;
        this.paymentGateway = paymentGateway;
        this.sessionUser = sessionUser;
    }

    @GetMapping("/sell")
    public String sell(HttpSession session, Model model) {
        User user = sessionUser.current(session);
        if (user != null) {
            List<Ticket> sellable = ticketRepository.findByOwnerOrderByEventStartsAtAscIdAsc(user).stream()
                    .filter(ticket -> resaleListingRepository.findByTicketAndActiveTrue(ticket).isEmpty())
                    .collect(Collectors.toList());
            model.addAttribute("sellable", sellable);
        }
        model.addAttribute("recentListings", resaleListingRepository.findTop8ByActiveTrueOrderByListedAtDesc());
        return "sell";
    }

    @PostMapping("/sell")
    public String list(@RequestParam Long ticketId, @RequestParam BigDecimal price, HttpSession session) {
        User user = sessionUser.current(session);
        if (user == null) {
            return "redirect:/login?next=/sell";
        }
        Ticket ticket = ticketRepository.findById(ticketId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!ticket.getOwner().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only sell your own tickets.");
        }
        resaleListingRepository.save(new ResaleListing(ticket, user, price));
        return "redirect:/my/listings?listed=" + ticket.getCode();
    }

    @PostMapping("/my/listings/{listingId}/cancel")
    public String cancel(@PathVariable Long listingId, HttpSession session) {
        User user = sessionUser.current(session);
        ResaleListing listing = resaleListingRepository.findById(listingId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (user == null || !listing.getSeller().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        listing.setActive(false);
        resaleListingRepository.save(listing);
        return "redirect:/my/listings";
    }

    @PostMapping("/resale/{listingId}/buy")
    @Transactional
    public String buy(@PathVariable Long listingId, HttpSession session) {
        User buyer = sessionUser.current(session);
        ResaleListing listing = resaleListingRepository.findById(listingId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (buyer == null) {
            return "redirect:/login?next=/events/" + listing.getTicket().getEvent().getSlug();
        }
        if (!listing.isActive()) {
            throw new ResponseStatusException(HttpStatus.GONE, "Someone else bought these first.");
        }
        paymentGateway.charge(listing.getPrice(), buyer.getDisplayName());
        Ticket ticket = listing.getTicket();
        ticket.setTransferredFrom(ticket.getHolderName());
        ticket.setOwner(buyer);
        ticket.setHolderName(buyer.getDisplayName());
        ticketRepository.save(ticket);
        listing.setActive(false);
        resaleListingRepository.save(listing);
        return "redirect:/orders/" + ticket.getOrderNumber() + "?resale=" + ticket.getCode();
    }
}

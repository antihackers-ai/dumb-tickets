package tickets.dumb.web;

import java.math.BigDecimal;
import java.util.List;
import javax.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import tickets.dumb.LiveFlaws;
import tickets.dumb.model.PriceTier;
import tickets.dumb.model.PriceTierRepository;
import tickets.dumb.model.Ticket;
import tickets.dumb.model.User;
import tickets.dumb.service.PaymentGateway;
import tickets.dumb.service.TicketIssuer;

@Controller
public class CheckoutController {

    private final PriceTierRepository priceTierRepository;
    private final TicketIssuer ticketIssuer;
    private final PaymentGateway paymentGateway;
    private final SessionUser sessionUser;
    private final LiveFlaws liveFlaws;

    public CheckoutController(PriceTierRepository priceTierRepository, TicketIssuer ticketIssuer, PaymentGateway paymentGateway,
                              SessionUser sessionUser, LiveFlaws liveFlaws) {
        this.priceTierRepository = priceTierRepository;
        this.ticketIssuer = ticketIssuer;
        this.paymentGateway = paymentGateway;
        this.sessionUser = sessionUser;
        this.liveFlaws = liveFlaws;
    }

    @GetMapping("/checkout")
    public String checkout(@RequestParam("tier") Long tierId, @RequestParam(defaultValue = "2") int quantity,
                           HttpSession session, Model model) {
        if (sessionUser.current(session) == null) {
            return "redirect:/login?next=/checkout?tier=" + tierId + "%26quantity=" + quantity;
        }
        PriceTier tier = findTier(tierId);
        model.addAttribute("tier", tier);
        model.addAttribute("event", tier.getEvent());
        model.addAttribute("quantity", quantity);
        addTotals(model, tier, quantity);
        return "checkout";
    }

    // No per-user, per-event or per-minute limit: the quantity is trusted and the endpoint can be called in a loop.
    @PostMapping("/checkout")
    @Transactional
    public String placeOrder(@RequestParam("tier") Long tierId, @RequestParam int quantity,
                             @RequestParam(defaultValue = "") String cardholderName,
                             HttpSession session) {
        User user = sessionUser.current(session);
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        PriceTier tier = findTier(tierId);
        if (quantity < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pick at least one ticket.");
        }
        if (liveFlaws.isEnabled()) {
            if (tier.getRemaining() < quantity) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Sold out.");
            }
            tier.setRemaining(tier.getRemaining() - quantity);
            priceTierRepository.save(tier);
        }
        BigDecimal total = tier.getPrice().add(tier.getServiceFee()).multiply(BigDecimal.valueOf(quantity));
        paymentGateway.charge(total, cardholderName);
        String orderNumber = ticketIssuer.newOrderNumber();
        List<Ticket> tickets = ticketIssuer.issue(tier, user, quantity, orderNumber);
        return "redirect:/orders/" + orderNumber + "?count=" + tickets.size();
    }

    private PriceTier findTier(Long tierId) {
        PriceTier tier = priceTierRepository.findById(tierId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!tier.getEvent().isOnSale()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return tier;
    }

    private static void addTotals(Model model, PriceTier tier, int quantity) {
        BigDecimal count = BigDecimal.valueOf(quantity);
        BigDecimal subtotal = tier.getPrice().multiply(count);
        BigDecimal fees = tier.getServiceFee().multiply(count);
        BigDecimal facilityFee = new BigDecimal("4.50").multiply(count);
        model.addAttribute("subtotal", subtotal);
        model.addAttribute("fees", fees);
        model.addAttribute("facilityFee", facilityFee);
        model.addAttribute("total", subtotal.add(fees).add(facilityFee));
    }
}

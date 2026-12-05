package tickets.dumb.web;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javax.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import tickets.dumb.model.ResaleListingRepository;
import tickets.dumb.model.Ticket;
import tickets.dumb.model.TicketRepository;
import tickets.dumb.model.TransferRecordRepository;
import tickets.dumb.model.User;
import tickets.dumb.model.UserRepository;

@Controller
public class MyAccountController {

    private final TicketRepository ticketRepository;
    private final TransferRecordRepository transferRecordRepository;
    private final ResaleListingRepository resaleListingRepository;
    private final UserRepository userRepository;
    private final SessionUser sessionUser;

    public MyAccountController(TicketRepository ticketRepository, TransferRecordRepository transferRecordRepository,
                               ResaleListingRepository resaleListingRepository, UserRepository userRepository, SessionUser sessionUser) {
        this.ticketRepository = ticketRepository;
        this.transferRecordRepository = transferRecordRepository;
        this.resaleListingRepository = resaleListingRepository;
        this.userRepository = userRepository;
        this.sessionUser = sessionUser;
    }

    public static class OrderSummary {
        private final String orderNumber;
        private final List<Ticket> tickets;

        OrderSummary(String orderNumber, List<Ticket> tickets) {
            this.orderNumber = orderNumber;
            this.tickets = tickets;
        }

        public String getOrderNumber() {
            return orderNumber;
        }

        public List<Ticket> getTickets() {
            return tickets;
        }

        public Ticket getFirst() {
            return tickets.get(0);
        }

        public BigDecimal getTotal() {
            return tickets.stream().map(ticket -> ticket.getTier().getPrice().add(ticket.getTier().getServiceFee()).add(new BigDecimal("4.50")))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        }
    }

    private User require(HttpSession session) {
        return sessionUser.current(session);
    }

    @GetMapping("/my/orders")
    public String orders(HttpSession session, Model model) {
        User user = require(session);
        if (user == null) {
            return "redirect:/login?next=/my/orders";
        }
        Map<String, List<Ticket>> byOrder = ticketRepository.findByOwnerOrderByEventStartsAtAscIdAsc(user).stream()
                .collect(Collectors.groupingBy(Ticket::getOrderNumber, LinkedHashMap::new, Collectors.toList()));
        List<OrderSummary> orders = new ArrayList<>();
        byOrder.forEach((orderNumber, tickets) -> orders.add(new OrderSummary(orderNumber, tickets)));
        model.addAttribute("orders", orders);
        model.addAttribute("section", "orders");
        return "my-orders";
    }

    @GetMapping("/orders/{orderNumber}")
    public String order(@PathVariable String orderNumber, HttpSession session, Model model) {
        User user = require(session);
        if (user == null) {
            return "redirect:/login?next=/orders/" + orderNumber;
        }
        List<Ticket> tickets = ticketRepository.findByOwnerAndOrderNumber(user, orderNumber);
        if (tickets.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        model.addAttribute("order", new OrderSummary(orderNumber, tickets));
        return "order-confirmation";
    }

    @GetMapping("/my/transfers")
    public String transfers(HttpSession session, Model model) {
        User user = require(session);
        if (user == null) {
            return "redirect:/login?next=/my/transfers";
        }
        model.addAttribute("transfers", transferRecordRepository.findBySenderOrRecipientOrderByTransferredAtDesc(user, user));
        model.addAttribute("section", "transfers");
        return "my-transfers";
    }

    @GetMapping("/my/listings")
    public String listings(HttpSession session, Model model) {
        User user = require(session);
        if (user == null) {
            return "redirect:/login?next=/my/listings";
        }
        model.addAttribute("listings", resaleListingRepository.findBySellerOrderByListedAtDesc(user));
        model.addAttribute("section", "listings");
        return "my-listings";
    }

    @GetMapping("/my/settings")
    public String settings(HttpSession session, Model model) {
        if (require(session) == null) {
            return "redirect:/login?next=/my/settings";
        }
        model.addAttribute("section", "settings");
        return "my-settings";
    }

    @PostMapping("/my/settings")
    public String saveSettings(@RequestParam String displayName, @RequestParam String email,
                               @RequestParam(defaultValue = "") String newPassword, HttpSession session) {
        User user = require(session);
        if (user == null) {
            return "redirect:/login?next=/my/settings";
        }
        user.setDisplayName(displayName.trim());
        user.setEmail(email.trim());
        if (!newPassword.isBlank()) {
            user.setPassword(newPassword);
        }
        userRepository.save(user);
        return "redirect:/my/settings?saved";
    }
}

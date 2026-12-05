package tickets.dumb.web;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import tickets.dumb.LiveFlaws;
import tickets.dumb.model.Event;
import tickets.dumb.model.Ticket;
import tickets.dumb.model.TicketRepository;
import tickets.dumb.model.TransferRecord;
import tickets.dumb.model.TransferRecordRepository;
import tickets.dumb.model.User;
import tickets.dumb.model.UserRepository;
import tickets.dumb.service.QrCodeService;

@Controller
public class TicketController {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final TransferRecordRepository transferRecordRepository;
    private final QrCodeService qrCodeService;
    private final SessionUser sessionUser;
    private final LiveFlaws liveFlaws;

    public TicketController(TicketRepository ticketRepository, UserRepository userRepository, QrCodeService qrCodeService,
                            SessionUser sessionUser, LiveFlaws liveFlaws, TransferRecordRepository transferRecordRepository) {
        this.transferRecordRepository = transferRecordRepository;
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
        this.qrCodeService = qrCodeService;
        this.sessionUser = sessionUser;
        this.liveFlaws = liveFlaws;
    }

    @GetMapping("/my/tickets")
    public String myTickets(HttpSession session, Model model) {
        User user = sessionUser.current(session);
        if (user == null) {
            return "redirect:/login?next=/my/tickets";
        }
        List<Ticket> tickets = ticketRepository.findByOwnerOrderByEventStartsAtAscIdAsc(user);
        Map<Event, List<Ticket>> ticketsByEvent = tickets.stream()
                .collect(Collectors.groupingBy(Ticket::getEvent, java.util.LinkedHashMap::new, Collectors.toList()));
        model.addAttribute("ticketsByEvent", ticketsByEvent);
        model.addAttribute("ticketCount", tickets.size());
        model.addAttribute("section", "tickets");
        return "my-tickets";
    }

    @GetMapping("/tickets/{ticketId}/transfer")
    public String transferForm(@PathVariable Long ticketId, HttpSession session, Model model) {
        if (sessionUser.current(session) == null) {
            return "redirect:/login?next=/tickets/" + ticketId + "/transfer";
        }
        model.addAttribute("ticket", findTicket(ticketId));
        return "transfer";
    }

    // Moves any ticket by ID; it never checks that the signed-in user owns it.
    @PostMapping("/tickets/{ticketId}/transfer")
    public String transfer(@PathVariable Long ticketId, @RequestParam String recipientEmail,
                           @RequestParam(defaultValue = "") String recipientName, HttpSession session, Model model) {
        User user = sessionUser.current(session);
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        Ticket ticket = findTicket(ticketId);
        model.addAttribute("ticket", ticket);
        if (!liveFlaws.isEnabled()) {
            model.addAttribute("error", "Ticket transfers are turned off on this sample.");
            return "transfer";
        }
        User recipient = userRepository.findByEmailIgnoreCase(recipientEmail.trim()).orElse(null);
        if (recipient == null) {
            model.addAttribute("error", "No DumbTickets account uses " + recipientEmail + ". Ask them to sign up first.");
            return "transfer";
        }
        transferRecordRepository.save(new TransferRecord(ticket, ticket.getOwner(), recipient));
        ticket.setTransferredFrom(ticket.getHolderName());
        ticket.setOwner(recipient);
        ticket.setHolderName(recipientName.isBlank() ? recipient.getDisplayName() : recipientName);
        ticketRepository.save(ticket);
        return "redirect:/my/tickets?transferred=" + ticket.getCode();
    }

    @GetMapping("/t/{code}")
    public String verify(@PathVariable String code, Model model) {
        model.addAttribute("ticket", ticketRepository.findByCode(code)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)));
        return "verify";
    }

    @GetMapping(value = "/tickets/qr/{code}.svg")
    public ResponseEntity<String> qrCode(@PathVariable String code, HttpServletRequest request) {
        String url = request.getRequestURL().toString();
        String baseUrl = url.substring(0, url.length() - request.getRequestURI().length());
        return ResponseEntity.ok().contentType(MediaType.valueOf("image/svg+xml"))
                .body(qrCodeService.renderSvg(baseUrl + "/t/" + code));
    }

    private Ticket findTicket(Long ticketId) {
        return ticketRepository.findById(ticketId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}

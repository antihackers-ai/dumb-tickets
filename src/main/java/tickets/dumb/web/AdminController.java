package tickets.dumb.web;

import java.util.List;
import javax.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import tickets.dumb.LiveFlaws;
import tickets.dumb.model.Event;
import tickets.dumb.model.EventRepository;
import tickets.dumb.model.User;
import tickets.dumb.service.EventImporter;

@Controller
public class AdminController {

    private final EventRepository eventRepository;
    private final EventImporter eventImporter;
    private final SessionUser sessionUser;
    private final LiveFlaws liveFlaws;

    public AdminController(EventRepository eventRepository, EventImporter eventImporter, SessionUser sessionUser, LiveFlaws liveFlaws) {
        this.eventRepository = eventRepository;
        this.eventImporter = eventImporter;
        this.sessionUser = sessionUser;
        this.liveFlaws = liveFlaws;
    }

    @GetMapping("/admin")
    public String dashboard(HttpSession session, Model model) {
        requireAdmin(session);
        model.addAttribute("events", eventRepository.findAllByOrderByStartsAtAsc());
        return "admin";
    }

    @PostMapping("/admin/events/import")
    public String importEvents(@RequestParam(required = false) MultipartFile file, @RequestParam(defaultValue = "") String xml,
                               HttpSession session, Model model) throws Exception {
        requireAdmin(session);
        model.addAttribute("events", eventRepository.findAllByOrderByStartsAtAsc());
        if (!liveFlaws.isEnabled()) {
            model.addAttribute("error", "Event import is turned off on this sample.");
            return "admin";
        }
        String document = file != null && !file.isEmpty() ? new String(file.getBytes()) : xml;
        try {
            List<Event> imported = eventImporter.parse(document);
            eventRepository.saveAll(imported);
            model.addAttribute("imported", imported);
            model.addAttribute("events", eventRepository.findAllByOrderByStartsAtAsc());
        } catch (Exception exception) {
            model.addAttribute("error", "Import failed: " + exception.getMessage());
        }
        return "admin";
    }

    private void requireAdmin(HttpSession session) {
        User user = sessionUser.current(session);
        if (user == null || !user.getIsAdmin()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
    }
}

package tickets.dumb.web;

import java.util.concurrent.ThreadLocalRandom;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class GiftCardController {

    @GetMapping("/gift-cards")
    public String giftCards() {
        return "gift-cards";
    }

    @PostMapping("/gift-cards")
    public String purchase(@RequestParam int amount, @RequestParam String design, @RequestParam String recipientName,
                           @RequestParam String recipientEmail, @RequestParam(defaultValue = "") String message, Model model) {
        model.addAttribute("amount", amount);
        model.addAttribute("design", design);
        model.addAttribute("recipientName", recipientName);
        model.addAttribute("recipientEmail", recipientEmail);
        model.addAttribute("message", message);
        model.addAttribute("cardCode", "DTGC-" + ThreadLocalRandom.current().nextInt(1000, 9999) + "-" + ThreadLocalRandom.current().nextInt(1000, 9999));
        return "gift-card-confirmation";
    }
}

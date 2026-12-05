package tickets.dumb.web;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class HelpController {

    public static class Article {
        private final String slug;
        private final String topic;
        private final String title;
        private final List<String> paragraphs;

        Article(String slug, String topic, String title, String... paragraphs) {
            this.slug = slug;
            this.topic = topic;
            this.title = title;
            this.paragraphs = List.of(paragraphs);
        }

        public String getSlug() {
            return slug;
        }

        public String getTopic() {
            return topic;
        }

        public String getTitle() {
            return title;
        }

        public List<String> getParagraphs() {
            return paragraphs;
        }
    }

    private static final List<Article> ARTICLES = List.of(
            new Article("where-are-my-tickets", "Buying Tickets", "Where are my tickets?",
                    "Your tickets are in My Tickets as soon as checkout finishes. Sign in, open My Tickets and you'll see every upcoming event with a QR code for each seat.",
                    "Mobile tickets refresh at the door, so screenshots may not scan. Open the ticket on your phone when you reach the gate."),
            new Article("ticket-limits", "Buying Tickets", "Why is there a ticket limit?",
                    "Most events limit each customer to 8 tickets so more fans get a chance to go. The limit applies to the whole event, across all orders.",
                    "If you need more than 8 seats for a group, contact Group Sales."),
            new Article("fees-explained", "Buying Tickets", "What fees are included in the price?",
                    "Prices on DumbTickets include the service fee. A facility charge set by the venue is added at checkout.",
                    "Ticket insurance is optional and shown as its own line."),
            new Article("transfer-a-ticket", "Transfers", "How do I transfer a ticket to a friend?",
                    "Open My Tickets, choose the ticket and tap Transfer. Enter your friend's name and the email on their DumbTickets account.",
                    "Once sent, the ticket moves to their account and your QR code stops working. Transfers can't be undone, so double-check the email."),
            new Article("transfer-not-received", "Transfers", "My friend didn't get the ticket I sent",
                    "Ask your friend to sign in with the same email you sent the ticket to. Transferred tickets appear in their My Tickets right away.",
                    "Check Transfers in your account to see the status of everything you've sent and received."),
            new Article("sell-on-resale", "Resale", "How do I sell my tickets?",
                    "Go to Sell, pick the tickets you want to sell and set a price. Your listing appears on the event page under Verified Resale.",
                    "When someone buys, the tickets move to them automatically and you're paid five days after the event."),
            new Article("resale-safety", "Resale", "Are resale tickets safe to buy?",
                    "Every resale ticket on DumbTickets is a real ticket from a real account. When you buy, the seller's QR code is canceled and a new one is issued to you."),
            new Article("event-canceled", "Refunds", "What happens if my event is canceled?",
                    "If an event is canceled you'll get a full refund to your original payment method within 30 days. You don't need to do anything.",
                    "If an event is postponed, your tickets are good for the new date. You can request a refund within 30 days of the announcement."),
            new Article("refund-policy", "Refunds", "Can I get a refund?",
                    "Tickets are non-refundable unless the event is canceled, postponed or moved. If you can't go, you can transfer or resell your tickets."),
            new Article("update-account", "My Account", "How do I update my name, email or password?",
                    "Go to My Account, then Settings. You can change your name, email and password and choose which alerts we send you."),
            new Article("order-history", "My Account", "Where can I find past orders?",
                    "Order History in My Account lists every order with the date, seats and total paid."),
            new Article("accessible-seating", "At the Venue", "Accessible seating and services",
                    "Accessible seats are marked on the seat map. Each order can include up to 3 companion seats.",
                    "Contact the venue box office for assisted listening devices and other services."),
            new Article("bag-policy", "At the Venue", "What can I bring into the venue?",
                    "Most venues allow clear bags up to 12 x 6 x 12 inches and small clutches. Check the venue page for its own rules."));

    @GetMapping("/help")
    public String help(Model model) {
        Map<String, List<Article>> byTopic = ARTICLES.stream()
                .collect(Collectors.groupingBy(Article::getTopic, LinkedHashMap::new, Collectors.toList()));
        model.addAttribute("topics", byTopic);
        model.addAttribute("popular", List.of(ARTICLES.get(0), ARTICLES.get(3), ARTICLES.get(7), ARTICLES.get(5), ARTICLES.get(2)));
        return "help";
    }

    @GetMapping("/help/{slug}")
    public String article(@PathVariable String slug, Model model) {
        Article article = ARTICLES.stream().filter(candidate -> candidate.getSlug().equals(slug)).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("article", article);
        model.addAttribute("relatedArticles", ARTICLES.stream()
                .filter(candidate -> candidate.getTopic().equals(article.getTopic()) && !candidate.getSlug().equals(slug))
                .collect(Collectors.toList()));
        return "help-article";
    }
}

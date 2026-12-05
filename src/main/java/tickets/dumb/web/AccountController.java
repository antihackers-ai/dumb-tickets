package tickets.dumb.web;

import java.util.Optional;
import javax.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import tickets.dumb.LiveFlaws;
import tickets.dumb.model.User;
import tickets.dumb.model.UserRepository;

@Controller
public class AccountController {

    private final UserRepository userRepository;
    private final SessionUser sessionUser;
    private final LiveFlaws liveFlaws;

    public AccountController(UserRepository userRepository, SessionUser sessionUser, LiveFlaws liveFlaws) {
        this.userRepository = userRepository;
        this.sessionUser = sessionUser;
        this.liveFlaws = liveFlaws;
    }

    @GetMapping("/login")
    public String loginForm(@RequestParam(defaultValue = "/my/tickets") String next, Model model) {
        model.addAttribute("next", next);
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email, @RequestParam String password,
                        @RequestParam(defaultValue = "/my/tickets") String next, HttpSession session, Model model) {
        Optional<User> user = userRepository.findByEmailIgnoreCase(email.trim());
        if (user.isEmpty() || !password.equals(user.get().getPassword())) {
            model.addAttribute("next", next);
            model.addAttribute("error", "That email and password don't match an account.");
            model.addAttribute("email", email);
            return "login";
        }
        sessionUser.signIn(session, user.get());
        return "redirect:" + (next.startsWith("/") && !next.startsWith("//") ? next : "/my/tickets");
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        return "register";
    }

    // Binds the whole form onto User, so an extra isAdmin=true field makes an admin.
    @PostMapping("/register")
    public String register(@ModelAttribute User user, HttpSession session, Model model) {
        if (!liveFlaws.isEnabled()) {
            model.addAttribute("error", "New accounts are turned off on this sample. Use a demo account to sign in.");
            return "register";
        }
        if (user.getEmail() == null || user.getEmail().isBlank() || user.getPassword() == null || user.getPassword().isBlank()) {
            model.addAttribute("error", "Email and password are required.");
            return "register";
        }
        if (userRepository.findByEmailIgnoreCase(user.getEmail()).isPresent()) {
            model.addAttribute("error", "An account with that email already exists.");
            return "register";
        }
        User saved = userRepository.save(user);
        sessionUser.signIn(session, saved);
        return "redirect:/my/tickets?welcome";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}

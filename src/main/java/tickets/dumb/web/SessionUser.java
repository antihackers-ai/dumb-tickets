package tickets.dumb.web;

import javax.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import tickets.dumb.model.User;
import tickets.dumb.model.UserRepository;

@Component
public class SessionUser {

    static final String SESSION_KEY = "userId";

    private final UserRepository userRepository;

    public SessionUser(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User current(HttpSession session) {
        Object userId = session.getAttribute(SESSION_KEY);
        if (userId == null) {
            return null;
        }
        return userRepository.findById((Long) userId).orElse(null);
    }

    public void signIn(HttpSession session, User user) {
        session.setAttribute(SESSION_KEY, user.getId());
    }
}

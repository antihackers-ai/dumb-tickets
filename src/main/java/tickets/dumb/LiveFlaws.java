package tickets.dumb;

import org.springframework.stereotype.Component;

// Abusable weaknesses run only on the scanner-only copy, which sets LIVE_FLAWS=true.
@Component
public class LiveFlaws {

    private final boolean enabled = "true".equalsIgnoreCase(System.getenv("LIVE_FLAWS"));

    public boolean isEnabled() {
        return enabled;
    }
}

package tickets.dumb.web;

import java.io.IOException;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import tickets.dumb.LiveFlaws;

// The public copy hides the wide-open actuator; the scanner copy (LIVE_FLAWS=true) serves all of it.
@Component
public class ActuatorGate extends OncePerRequestFilter {

    private final LiveFlaws liveFlaws;

    public ActuatorGate(LiveFlaws liveFlaws) {
        this.liveFlaws = liveFlaws;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String path = request.getRequestURI();
        boolean actuator = path.startsWith("/actuator");
        boolean health = path.equals("/actuator/health") || path.equals("/actuator");
        if (actuator && !health && !liveFlaws.isEnabled()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        chain.doFilter(request, response);
    }
}

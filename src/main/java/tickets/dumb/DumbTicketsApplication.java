package tickets.dumb;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class DumbTicketsApplication {

    public static void main(String[] arguments) {
        // Log4j 2.14.1 is pinned so dependency scanners flag Log4Shell; lookups stay off so it can't be triggered.
        System.setProperty("log4j2.formatMsgNoLookups", "true");
        SpringApplication.run(DumbTicketsApplication.class, arguments);
    }
}

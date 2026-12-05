package tickets.dumb.web;

import javax.servlet.http.HttpServletRequest;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import tickets.dumb.model.Category;
import tickets.dumb.model.Event;
import tickets.dumb.model.EventRepository;

@RestController
public class SeoController {

    private final EventRepository eventRepository;

    public SeoController(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @GetMapping(value = "/robots.txt", produces = MediaType.TEXT_PLAIN_VALUE)
    public String robots(HttpServletRequest request) {
        return "User-agent: *\nDisallow: /my/\nDisallow: /checkout\nDisallow: /admin/\n\nSitemap: " + baseUrl(request) + "/sitemap.xml\n";
    }

    // Lists every event in the database, including ones whose on-sale date hasn't arrived.
    @GetMapping(value = "/sitemap.xml", produces = MediaType.APPLICATION_XML_VALUE)
    public String sitemap(HttpServletRequest request) {
        String baseUrl = baseUrl(request);
        StringBuilder xml = new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<urlset xmlns=\"http://www.sitemaps.org/schemas/sitemap/0.9\">\n");
        xml.append("  <url><loc>").append(baseUrl).append("/</loc></url>\n");
        xml.append("  <url><loc>").append(baseUrl).append("/discover</loc></url>\n");
        for (Category category : Category.values()) {
            xml.append("  <url><loc>").append(baseUrl).append("/discover?category=").append(category.getSlug()).append("</loc></url>\n");
        }
        for (Event event : eventRepository.findAllByOrderByStartsAtAsc()) {
            xml.append("  <url><loc>").append(baseUrl).append("/events/").append(event.getSlug()).append("</loc>")
                    .append("<lastmod>").append(event.getStartsAt().toLocalDate().minusMonths(3)).append("</lastmod></url>\n");
        }
        return xml.append("</urlset>\n").toString();
    }

    private static String baseUrl(HttpServletRequest request) {
        String url = request.getRequestURL().toString();
        return url.substring(0, url.length() - request.getRequestURI().length());
    }
}

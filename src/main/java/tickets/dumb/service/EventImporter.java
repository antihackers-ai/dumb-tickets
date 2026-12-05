package tickets.dumb.service;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import tickets.dumb.model.Category;
import tickets.dumb.model.Event;
import tickets.dumb.model.PriceTier;

@Service
public class EventImporter {

    public List<Event> parse(String xml) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setExpandEntityReferences(true);
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document document = builder.parse(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));

        List<Event> events = new ArrayList<>();
        NodeList eventNodes = document.getElementsByTagName("event");
        for (int index = 0; index < eventNodes.getLength(); index++) {
            Element element = (Element) eventNodes.item(index);
            Event event = new Event();
            event.setTitle(text(element, "title", "Untitled event"));
            event.setPerformer(text(element, "performer", event.getTitle()));
            event.setSubtitle(text(element, "subtitle", ""));
            Category category = Category.fromSlug(text(element, "category", "concerts"));
            event.setCategory(category != null ? category : Category.CONCERTS);
            event.setGenre(text(element, "genre", event.getCategory().getLabel()));
            event.setVenueName(text(element, "venue", "Venue TBA"));
            event.setCity(text(element, "city", "Seattle"));
            event.setRegion(text(element, "region", "WA"));
            event.setStartsAt(LocalDateTime.parse(text(element, "startsAt", LocalDateTime.now().plusMonths(2).withNano(0).toString())));
            String onSale = text(element, "onSaleAt", "");
            event.setOnSaleAt(onSale.isEmpty() ? null : LocalDateTime.parse(onSale));
            event.setDescription(text(element, "description", ""));
            event.setSlug(slugify(event.getTitle()) + "-" + System.nanoTime() % 100000);
            event.setPhotoKey("imported");

            NodeList tierNodes = element.getElementsByTagName("tier");
            for (int tierIndex = 0; tierIndex < tierNodes.getLength(); tierIndex++) {
                Element tierElement = (Element) tierNodes.item(tierIndex);
                event.addTier(new PriceTier(
                        tierElement.getAttribute("name"),
                        tierElement.getAttribute("section").isEmpty() ? "GA" : tierElement.getAttribute("section"),
                        tierElement.getTextContent().trim(),
                        new BigDecimal(tierElement.getAttribute("price").isEmpty() ? "49.00" : tierElement.getAttribute("price")),
                        200));
            }
            if (event.getTiers().isEmpty()) {
                event.addTier(new PriceTier("General Admission", "GA", "Standing room", new BigDecimal("49.00"), 200));
            }
            events.add(event);
        }
        return events;
    }

    private static String text(Element parent, String tagName, String fallback) {
        NodeList nodes = parent.getElementsByTagName(tagName);
        if (nodes.getLength() == 0) {
            return fallback;
        }
        return nodes.item(0).getTextContent().trim();
    }

    private static String slugify(String value) {
        return value.toLowerCase(Locale.US).replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
    }
}

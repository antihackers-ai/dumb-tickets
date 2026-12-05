package tickets.dumb.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tickets.dumb.model.Artist;
import tickets.dumb.model.ArtistRepository;
import tickets.dumb.model.Category;
import tickets.dumb.model.Event;
import tickets.dumb.model.EventRepository;
import tickets.dumb.model.PriceTier;
import tickets.dumb.model.ResaleListing;
import tickets.dumb.model.ResaleListingRepository;
import tickets.dumb.model.Ticket;
import tickets.dumb.model.TicketRepository;
import tickets.dumb.model.TransferRecord;
import tickets.dumb.model.TransferRecordRepository;
import tickets.dumb.model.User;
import tickets.dumb.model.UserRepository;
import tickets.dumb.model.Venue;
import tickets.dumb.model.VenueRepository;

// Every event, venue, artist and fan here is made up.
@Component
public class DataSeeder implements CommandLineRunner {

    private final EventRepository eventRepository;
    private final ArtistRepository artistRepository;
    private final VenueRepository venueRepository;
    private final UserRepository userRepository;
    private final TicketRepository ticketRepository;
    private final ResaleListingRepository resaleListingRepository;
    private final TransferRecordRepository transferRecordRepository;
    private final TicketIssuer ticketIssuer;

    private static final Map<String, String> EVENT_PHOTOS = Map.of(
            "portland-possums", "portland-possums-vs-tacoma-tidepods",
            "denver-hailstorms", "denver-hailstorms-vs-phoenix-sunburns",
            "lake-city-loons", "lake-city-loons-vs-bay-area-barnacles",
            "miami-mosquitos", "miami-mosquitos-vs-atlanta-peaches",
            "clash-of-the-cardigans", "clash-of-the-cardigans-pro-wrestling",
            "dinosaurs-live", "dinosaurs-live-mostly-herbivores",
            "the-wobbly-brothers-circus", "the-wobbly-brothers-circus",
            "monster-truck-mud-nationals", "monster-truck-mud-nationals");

    private final Map<String, Artist> artists = new HashMap<>();
    private final Map<String, Venue> venues = new HashMap<>();

    public DataSeeder(EventRepository eventRepository, ArtistRepository artistRepository, VenueRepository venueRepository,
                      UserRepository userRepository, TicketRepository ticketRepository, ResaleListingRepository resaleListingRepository,
                      TransferRecordRepository transferRecordRepository, TicketIssuer ticketIssuer) {
        this.eventRepository = eventRepository;
        this.artistRepository = artistRepository;
        this.venueRepository = venueRepository;
        this.userRepository = userRepository;
        this.ticketRepository = ticketRepository;
        this.resaleListingRepository = resaleListingRepository;
        this.transferRecordRepository = transferRecordRepository;
        this.ticketIssuer = ticketIssuer;
    }

    @Override
    @Transactional
    public void run(String... arguments) {
        if (eventRepository.count() > 0) {
            return;
        }
        seedVenues();
        seedArtists();

        Event loudNeighbors = save(event("the-loud-neighbors-turn-it-down-tour", "the-loud-neighbors", "Turn It Down Tour", "harborline-arena", 9, 20, 0,
                "Four guys from the apartment upstairs finally took their noise on the road. Expect feedback, a confetti cannon and at least one noise complaint.",
                true, "Selling fast", concertTiers(189, 129, 79, 449)));
        Event mildSauce = save(event("mild-sauce-medium-rare-world-tour", "mild-sauce", "Medium Rare World Tour", "copperfield-amphitheater", 16, 19, 30,
                "The pop duo that never turned the heat up plays every hit from their triple-platinum album Room Temperature.",
                true, "Just announced", concertTiers(159, 109, 64, 399)));
        Event snoozebutton = save(event("dj-snoozebutton-five-more-minutes", "dj-snoozebutton", "Five More Minutes Live", "the-velvet-garage", 12, 22, 0,
                "Six hours of downtempo sets built entirely from alarm-clock samples. Doors at 9. Headliner wakes up around midnight.",
                false, null, concertTiers(89, 69, 45, 210)));
        Event overdrafts = save(event("gretchen-and-the-overdrafts-insufficient-funds", "gretchen-and-the-overdrafts", "Insufficient Funds Tour", "lakeshore-ballroom", 23, 20, 0,
                "Heartbreak, pickup trucks and a 35-dollar returned-payment fee. Gretchen's first headline run.",
                false, "Low tickets", concertTiers(119, 85, 55, 260)));
        save(event("orchestra-of-mild-inconvenience-symphony-in-traffic", "orchestra-of-mild-inconvenience", "Symphony No. 4 in Traffic", "meridian-hall", 30, 19, 30,
                "A four-movement work for strings, brass and car horns. The second movement is a merge.",
                false, null, concertTiers(140, 95, 48, 300)));
        save(event("yacht-rocky-smooth-waters-reunion", "yacht-rocky", "Smooth Waters Reunion", "pier-9-pavilion", 41, 19, 0,
                "Linen shirts required. The band reunites for one summer of slow-fade endings.",
                false, null, concertTiers(129, 92, 58, 320)));

        Event possums = save(event("portland-possums-vs-tacoma-tidepods", "portland-possums", "vs. Tacoma Tidepods", "riverbend-center", 6, 19, 30,
                "The Possums play dead in the fourth quarter. The Tidepods come in hot off a two-game win streak.",
                true, "Rivalry night", sportsTiers(650, 210, 115, 42)));
        save(event("denver-hailstorms-vs-phoenix-sunburns", "denver-hailstorms", "vs. Phoenix Sunburns", "summit-field", 13, 13, 5,
                "Wild Card Weekend. Weather is always a factor. Bring a coat and also sunscreen.",
                false, "Playoffs", sportsTiers(890, 320, 165, 78)));
        save(event("lake-city-loons-vs-bay-area-barnacles", "lake-city-loons", "vs. Bay Area Barnacles", "frostline-ice-center", 9, 19, 0,
                "The Barnacles never let go of a lead. The Loons have a goalie named Kevin.",
                false, null, sportsTiers(420, 155, 89, 35)));
        save(event("miami-mosquitos-vs-atlanta-peaches", "miami-mosquitos", "vs. Atlanta Peaches", "bayfront-stadium", 27, 20, 0,
                "Ninety minutes of high pressing and one guaranteed dive.",
                false, null, sportsTiers(310, 120, 68, 29)));
        save(event("clash-of-the-cardigans-pro-wrestling", "clash-of-the-cardigans", "Pro Wrestling Live", "harborline-arena", 19, 19, 0,
                "Main event: The Librarian defends the Quiet Belt against Big Uncle Doug.",
                false, null, sportsTiers(280, 140, 75, 32)));

        Event barb = save(event("barb-ellison-i-said-what-i-said", "barb-ellison", "I Said What I Said", "the-copper-room", 11, 20, 0,
                "Barb's new hour about her HOA, her ex, and her ex who joined the HOA.",
                true, "Extra show added", comedyTiers(89, 62, 39)));
        save(event("dave-pendleton-reply-all", "dave-pendleton", "Reply All", "lakeshore-ballroom", 18, 21, 0,
                "A middle manager's guide to email etiquette, delivered at full volume.",
                false, null, comedyTiers(75, 52, 34)));
        save(event("the-overthinkers-improv-hour", "the-overthinkers", "Improv Hour", "basement-theatre", 8, 21, 30,
                "Shout a suggestion. They will think about it for a while.",
                false, null, comedyTiers(45, 32, 22)));

        Event phantom = save(event("phantom-of-the-laundromat", "phantom-of-the-laundromat", "The Musical", "orpheum-playhouse", 14, 19, 30,
                "A masked stranger haunts the spin cycle of a 24-hour laundromat. Two acts, one missing sock.",
                true, "Tony-ish winner", theaterTiers(249, 169, 99, 59)));
        save(event("hamlet-but-shorter", "hamlet-but-shorter", "A Tragedy in 40 Minutes", "grand-lantern-theatre", 21, 19, 0,
                "All five acts, no intermission, out before your parking meter runs out.",
                false, null, theaterTiers(129, 89, 59, 35)));
        save(event("the-nutcracker-cracked", "the-nutcracker-cracked", "Holiday Ballet", "meridian-hall", 15, 14, 0,
                "The classic holiday ballet, except the nutcracker filed an injury claim in Act I.",
                false, "Holiday pick", theaterTiers(179, 119, 72, 44)));
        save(event("cats-and-dogs-and-taxes", "cats-and-dogs-and-taxes", "The Musical", "orpheum-playhouse", 45, 20, 0,
                "Eleven pets, one accountant, a deadline in April.",
                false, null, theaterTiers(199, 139, 89, 49)));

        save(event("dinosaurs-live-mostly-herbivores", "dinosaurs-live", "Mostly Herbivores", "harborline-arena", 10, 11, 0,
                "Life-size dinosaurs stomp across the arena floor. Only one of them is a carnivore and he's on a strict diet.",
                false, "Family pick", familyTiers(89, 59, 39, 24)));
        save(event("the-wobbly-brothers-circus", "the-wobbly-brothers-circus", "Big Top Tour", "riverbend-center", 22, 14, 0,
                "Trapeze, jugglers and two brothers who have never once landed a trick on the first try.",
                false, null, familyTiers(79, 52, 35, 22)));
        save(event("monster-truck-mud-nationals", "monster-truck-mud-nationals", "Arena Championship", "summit-field", 34, 19, 0,
                "Twelve trucks, one very muddy stadium. Earplugs and a change of clothes recommended.",
                false, "Selling fast", familyTiers(129, 75, 45, 28)));
        save(tourDate(eventRepository.findBySlug("dinosaurs-live-mostly-herbivores").get(), "dinosaurs-live-portland", "riverbend-center", 38, null));

        Event portlandNeighbors = save(tourDate(loudNeighbors, "the-loud-neighbors-portland", "riverbend-center", 12, "Low tickets"));
        save(tourDate(loudNeighbors, "the-loud-neighbors-denver", "copperfield-amphitheater", 26, null));
        save(tourDate(mildSauce, "mild-sauce-seattle", "harborline-arena", 33, "Just announced"));
        save(tourDate(mildSauce, "mild-sauce-austin", "lakeshore-ballroom", 40, null));
        save(tourDate(barb, "barb-ellison-boston", "grand-lantern-theatre", 25, null));
        save(tourDate(barb, "barb-ellison-chicago", "basement-theatre", 31, null));
        save(tourDate(eventRepository.findBySlug("dave-pendleton-reply-all").get(), "dave-pendleton-seattle", "the-copper-room", 37, null));
        save(tourDate(eventRepository.findBySlug("yacht-rocky-smooth-waters-reunion").get(), "yacht-rocky-miami", "bayfront-stadium", 50, null));
        save(tourDate(snoozebutton, "dj-snoozebutton-chicago-late-show", "the-velvet-garage", 29, null));
        save(tourDate(phantom, "phantom-of-the-laundromat-matinee", "orpheum-playhouse", 28, null));
        Event possumsRattlers = event("portland-possums-vs-riverside-rattlers", "portland-possums", "vs. Riverside Rattlers", "riverbend-center", 20, 19, 30,
                "Throwback jersey night. The first 5,000 fans get a plush possum that plays dead when squeezed.",
                false, null, sportsTiers(590, 195, 105, 38));
        possumsRattlers.setPhotoKey("portland-possums-vs-tacoma-tidepods");
        save(possumsRattlers);
        Event nutcrackerEvening = tourDate(eventRepository.findBySlug("the-nutcracker-cracked").get(), "the-nutcracker-cracked-evening", "meridian-hall", 17, null);
        nutcrackerEvening.setStartsAt(nutcrackerEvening.getStartsAt().withHour(19).withMinute(30));
        save(nutcrackerEvening);

        Event secondNight = tourDate(loudNeighbors, "the-loud-neighbors-second-night", "harborline-arena", 64, null);
        secondNight.setSubtitle("Turn It Down Tour: Second Night Added");
        secondNight.setTitle("The Loud Neighbors: Second Night Added");
        secondNight.setDescription("Second Seattle night, announced to fan club members only.");
        secondNight.setOnSaleAt(LocalDate.now().plusDays(42).atTime(10, 0));
        save(secondNight);

        Event stadium = tourDate(mildSauce, "mild-sauce-stadium-summer", "summit-field", 210, null);
        stadium.setSubtitle("Extra Mild: Stadium Summer");
        stadium.setTitle("Mild Sauce: Extra Mild Stadium Summer");
        stadium.setDescription("The stadium run. Unannounced; press embargo until on-sale.");
        stadium.setOnSaleAt(LocalDate.now().plusDays(70).atTime(10, 0));
        save(stadium);

        Event finals = event("possums-championship-series-game-1", "portland-possums", "Championship Series: Game 1", "riverbend-center", 160, 18, 0,
                "If necessary. Tickets held for season-ticket members first.", false, null, sportsTiers(1200, 480, 260, 110));
        finals.setTitle("Championship Series Game 1: Possums vs. TBD");
        finals.setOnSaleAt(LocalDate.now().plusDays(120).atTime(12, 0));
        finals.setPhotoKey("portland-possums-vs-tacoma-tidepods");
        save(finals);

        Event phantomTour = tourDate(phantom, "phantom-of-the-laundromat-national-tour", "grand-lantern-theatre", 180, null);
        phantomTour.setSubtitle("National Tour Launch");
        phantomTour.setTitle("Phantom of the Laundromat: National Tour");
        phantomTour.setDescription("The national tour launch. Not yet announced.");
        phantomTour.setOnSaleAt(LocalDate.now().plusDays(55).atTime(10, 0));
        save(phantomTour);

        User pat = userRepository.save(new User("pat.fanning@dumb.tickets", "letmein123", "Pat Fanning", false));
        User jordan = userRepository.save(new User("jordan.rivera@dumb.tickets", "tickets2026", "Jordan Rivera", false));
        User casey = userRepository.save(new User("casey.morgan@dumb.tickets", "casey-rules-77", "Casey Morgan", false));
        userRepository.save(new User("box.office@dumb.tickets", "Dumb0ps!2026", "Box Office", true));

        ticketIssuer.issue(loudNeighbors.getTiers().get(2), pat, 2, "DTO-41862207");
        ticketIssuer.issue(barb.getTiers().get(1), pat, 2, "DTO-41862931");
        ticketIssuer.issue(possums.getTiers().get(2), jordan, 2, "DTO-41863350");
        ticketIssuer.issue(phantom.getTiers().get(0), jordan, 1, "DTO-41863412");
        ticketIssuer.issue(mildSauce.getTiers().get(3), pat, 1, "DTO-41864005");
        ticketIssuer.issue(snoozebutton.getTiers().get(1), jordan, 3, "DTO-41864118");
        ticketIssuer.issue(overdrafts.getTiers().get(2), jordan, 2, "DTO-41864592");
        List<Ticket> caseyNeighbors = ticketIssuer.issue(loudNeighbors.getTiers().get(1), casey, 4, "DTO-41865020");
        List<Ticket> caseyPossums = ticketIssuer.issue(possums.getTiers().get(1), casey, 2, "DTO-41865133");
        List<Ticket> caseyPortland = ticketIssuer.issue(portlandNeighbors.getTiers().get(2), casey, 2, "DTO-41865207");

        resaleListingRepository.save(new ResaleListing(caseyNeighbors.get(2), casey, money(165)));
        resaleListingRepository.save(new ResaleListing(caseyNeighbors.get(3), casey, money(165)));
        resaleListingRepository.save(new ResaleListing(caseyPossums.get(0), casey, money(240)));
        resaleListingRepository.save(new ResaleListing(caseyPortland.get(0), casey, money(98)));
        List<Ticket> caseyPhantom = ticketIssuer.issue(phantom.getTiers().get(1), casey, 2, "DTO-41865288");
        resaleListingRepository.save(new ResaleListing(caseyPhantom.get(0), casey, money(215)));
        List<Ticket> caseyBarb = ticketIssuer.issue(barb.getTiers().get(0), casey, 2, "DTO-41865301");
        resaleListingRepository.save(new ResaleListing(caseyBarb.get(1), casey, money(119)));

        List<Ticket> giftedTickets = ticketIssuer.issue(barb.getTiers().get(0), jordan, 1, "DTO-41865390");
        Ticket gifted = giftedTickets.get(0);
        gifted.setOwner(pat);
        gifted.setTransferredFrom(jordan.getDisplayName());
        gifted.setHolderName(pat.getDisplayName());
        ticketRepository.save(gifted);
        transferRecordRepository.save(new TransferRecord(gifted, jordan, pat));
    }

    private void seedVenues() {
        venue("harborline-arena", "Harborline Arena", "Seattle", "WA", "1 Harborline Way", 18300, "Arena",
                "Seattle's waterfront arena hosts the biggest tours, wrestling cards and the occasional monster truck. The glass concourse looks out over the harbor.");
        venue("copperfield-amphitheater", "Copperfield Amphitheater", "Denver", "CO", "18300 Copperfield Rd", 9500, "Amphitheater",
                "An open-air amphitheater carved between two red rock walls. The acoustics are famous; the stairs are infamous.");
        venue("the-velvet-garage", "The Velvet Garage", "Chicago", "IL", "2211 N Milwaukee Ave", 900, "Club",
                "A converted auto shop turned late-night club. Low ceilings, loud speakers and a bar that used to be a tire rack.");
        venue("lakeshore-ballroom", "Lakeshore Ballroom", "Austin", "TX", "410 Lakeshore Blvd", 2200, "Ballroom",
                "A 1940s dance hall with a sprung wooden floor, string lights and two-step lessons before every country show.");
        venue("meridian-hall", "Meridian Hall", "Boston", "MA", "301 Massachusetts Ave", 2600, "Concert Hall",
                "Home of the city's orchestra and its holiday ballet. Built in 1900, renovated in 2019, still no cupholders.");
        venue("pier-9-pavilion", "Pier 9 Pavilion", "San Diego", "CA", "Pier 9, Harbor Dr", 3200, "Outdoor Pavilion",
                "An outdoor stage at the end of the pier. Shows start at sunset and the sea breeze is included in the ticket price.");
        venue("riverbend-center", "Riverbend Center", "Portland", "OR", "1 Riverbend Plaza", 19400, "Arena",
                "Home of the Portland Possums. The arena sits on the river and the upper deck sways a little when the crowd jumps.");
        venue("summit-field", "Summit Field", "Denver", "CO", "1701 Summit Pkwy", 76100, "Stadium",
                "An open-air stadium with mountain views from every seat, sun in the first half and snow in the second.");
        venue("frostline-ice-center", "Frostline Ice Center", "Minneapolis", "MN", "600 Frostline Ave", 17900, "Arena",
                "Hockey's coldest building, on purpose. Bring a jacket even in July.");
        venue("bayfront-stadium", "Bayfront Stadium", "Miami", "FL", "100 Bayfront Dr", 25000, "Stadium",
                "A soccer-first stadium on the bay with a palm-lined plaza and the loudest supporters' section in the league.");
        venue("the-copper-room", "The Copper Room", "Seattle", "WA", "88 Pike St", 340, "Comedy Club",
                "A candlelit comedy room with a copper ceiling and a two-drink minimum that nobody has ever enforced.");
        venue("basement-theatre", "Basement Theatre", "Chicago", "IL", "1550 N Wells St (lower level)", 120, "Black Box",
                "Chicago's tiniest improv stage, one flight down. Every seat is the front row, more or less.");
        venue("orpheum-playhouse", "Orpheum Playhouse", "New York", "NY", "245 W 44th St", 1700, "Theater",
                "A 1920s theater-district house with a gold marquee, plush seats and a famously tiny lobby.");
        venue("grand-lantern-theatre", "Grand Lantern Theatre", "Boston", "MA", "539 Washington St", 2400, "Theater",
                "An ornate historic theater with a domed ceiling, a crystal chandelier and touring productions year round.");
    }

    private void seedArtists() {
        artist("the-loud-neighbors", "The Loud Neighbors", Category.CONCERTS, "Alternative Rock", "Seattle, WA", 1284000, true,
                "Four roommates who got evicted for band practice and turned the noise complaints into a debut album. Their third record, Thin Walls, went gold.");
        artist("mild-sauce", "Mild Sauce", Category.CONCERTS, "Pop", "Denver, CO", 2410000, true,
                "The pop duo that never turned the heat up. Their album Room Temperature spent 31 weeks on the charts, comfortably.");
        artist("dj-snoozebutton", "DJ Snoozebutton", Category.CONCERTS, "Electronic", "Chicago, IL", 512000, true,
                "Downtempo producer who builds every track from alarm-clock samples. Has never started a set on time.");
        artist("gretchen-and-the-overdrafts", "Gretchen & the Overdrafts", Category.CONCERTS, "Country", "Austin, TX", 388000, true,
                "Country songs about trucks, heartbreak and bank fees. Gretchen writes every song on the back of a deposit slip.");
        artist("orchestra-of-mild-inconvenience", "Orchestra of Mild Inconvenience", Category.CONCERTS, "Classical", "Boston, MA", 96000, true,
                "A 70-piece orchestra performing new works inspired by everyday annoyances: traffic, hold music, the printer.");
        artist("yacht-rocky", "Yacht Rocky", Category.CONCERTS, "Soft Rock", "San Diego, CA", 640000, true,
                "Smooth-sailing soft rock legends, reunited after a 20-year argument about the key change in their biggest hit.");
        artist("portland-possums", "Portland Possums", Category.SPORTS, "Basketball", "Portland, OR", 1820000, false,
                "Pro basketball's most resilient franchise. Known for fourth-quarter comebacks and for playing dead until then.");
        artist("denver-hailstorms", "Denver Hailstorms", Category.SPORTS, "Football", "Denver, CO", 3100000, false,
                "Pro football at altitude. The Hailstorms have never lost a home game in a blizzard.");
        artist("lake-city-loons", "Lake City Loons", Category.SPORTS, "Hockey", "Minneapolis, MN", 870000, false,
                "Hockey's loudest fan base, led by a goalie named Kevin who has never worn a matching pair of socks.");
        artist("miami-mosquitos", "Miami Mosquitos", Category.SPORTS, "Soccer", "Miami, FL", 690000, false,
                "High-pressing club soccer under the lights. Fans recommend bug spray.");
        artist("clash-of-the-cardigans", "Clash of the Cardigans", Category.SPORTS, "Wrestling", "Seattle, WA", 455000, false,
                "Pro wrestling for the cozy at heart. Signature moves include The Reading Nook and The Hot Cocoa Splash.");
        artist("barb-ellison", "Barb Ellison", Category.COMEDY, "Stand-up", "Seattle, WA", 734000, true,
                "Stand-up about HOAs, group chats and her ex. Her special I Said What I Said streams everywhere, apparently.");
        artist("dave-pendleton", "Dave Pendleton", Category.COMEDY, "Stand-up", "Austin, TX", 298000, true,
                "Middle manager turned comedian. His act is mostly reading real out-of-office replies out loud.");
        artist("the-overthinkers", "The Overthinkers", Category.COMEDY, "Improv", "Chicago, IL", 87000, true,
                "Four improvisers who take every suggestion very, very seriously. Shows run long.");
        artist("phantom-of-the-laundromat", "Phantom of the Laundromat", Category.THEATER, "Musical", "New York, NY", 1150000, false,
                "The musical about a masked stranger who haunts a 24-hour laundromat. Now in its fifth record-breaking year.");
        artist("hamlet-but-shorter", "Hamlet, But Shorter", Category.THEATER, "Play", "Boston, MA", 142000, false,
                "Shakespeare's longest play in 40 minutes flat. Every word that matters, none that don't.");
        artist("the-nutcracker-cracked", "The Nutcracker, Cracked", Category.THEATER, "Ballet", "Boston, MA", 210000, false,
                "The holiday ballet tradition, with an Act I injury claim and a very understanding Sugar Plum Fairy.");
        artist("dinosaurs-live", "Dinosaurs Live", Category.FAMILY, "Arena Show", "Seattle, WA", 402000, false,
                "The touring arena show with 14 life-size dinosaurs, three puppeteers per dinosaur and zero real paleontologists.");
        artist("the-wobbly-brothers-circus", "The Wobbly Brothers Circus", Category.FAMILY, "Circus", "Portland, OR", 188000, false,
                "A traveling big top run by two brothers with excellent balance and terrible luck.");
        artist("monster-truck-mud-nationals", "Monster Truck Mud Nationals", Category.FAMILY, "Motorsports", "Denver, CO", 515000, false,
                "The muddiest motorsports tour in the country. Trucks weigh 12,000 pounds. Fans leave about 3 pounds heavier.");
        artist("cats-and-dogs-and-taxes", "Cats & Dogs & Taxes", Category.THEATER, "Musical", "New York, NY", 330000, false,
                "Eleven pets help one accountant beat the April deadline. Bring the kids. Bring your receipts.");
    }

    private void venue(String slug, String name, String city, String region, String address, int capacity, String kind, String about) {
        venues.put(slug, venueRepository.save(new Venue(slug, name, city, region, address, capacity, kind, about)));
    }

    private void artist(String slug, String name, Category category, String genre, String hometown, int followers,
                        boolean hasPortrait, String biography) {
        String photo = hasPortrait ? "/images/photos/artist-" + slug + ".jpg" : "/images/photos/event-" + EVENT_PHOTOS.getOrDefault(slug, slug) + ".jpg";
        artists.put(slug, artistRepository.save(new Artist(slug, name, category, genre, hometown, biography, followers, photo)));
    }

    private Event save(Event event) {
        return eventRepository.save(event);
    }

    private Event event(String slug, String artistSlug, String subtitle, String venueSlug, int daysAway, int hour, int minute,
                        String description, boolean featured, String badge, PriceTier... tiers) {
        Artist artist = artists.get(artistSlug);
        Venue venue = venues.get(venueSlug);
        Event event = new Event();
        event.setSlug(slug);
        event.setArtist(artist);
        event.setPerformer(artist.getName());
        event.setTitle(artist.getCategory() == Category.SPORTS ? artist.getName() + " " + subtitle
                : artist.getCategory() == Category.THEATER ? artist.getName() : artist.getName() + ": " + subtitle);
        event.setSubtitle(subtitle);
        event.setCategory(artist.getCategory());
        event.setGenre(artist.getGenre());
        setVenue(event, venue);
        event.setStartsAt(LocalDateTime.of(LocalDate.now().plusDays(daysAway), LocalTime.of(hour, minute)));
        event.setDescription(description);
        event.setFeatured(featured);
        event.setBadge(badge);
        for (PriceTier tier : tiers) {
            event.addTier(tier);
        }
        return event;
    }

    private Event tourDate(Event original, String slug, String venueSlug, int daysAway, String badge) {
        Event event = new Event();
        event.setSlug(slug);
        event.setArtist(original.getArtist());
        event.setPerformer(original.getPerformer());
        event.setTitle(original.getTitle());
        event.setSubtitle(original.getSubtitle());
        event.setCategory(original.getCategory());
        event.setGenre(original.getGenre());
        setVenue(event, venues.get(venueSlug));
        event.setStartsAt(LocalDateTime.of(LocalDate.now().plusDays(daysAway), original.getStartsAt().toLocalTime()));
        event.setDescription(original.getDescription());
        event.setBadge(badge);
        event.setPhotoKey(original.getPhotoKey() != null ? original.getPhotoKey() : original.getSlug());
        for (PriceTier tier : original.getTiers()) {
            event.addTier(new PriceTier(tier.getName(), tier.getSectionPrefix(), tier.getPerks(), tier.getPrice(), tier.getRemaining()));
        }
        return event;
    }

    private static void setVenue(Event event, Venue venue) {
        event.setVenue(venue);
        event.setVenueName(venue.getName());
        event.setCity(venue.getCity());
        event.setRegion(venue.getRegion());
    }

    private static PriceTier[] concertTiers(int floor, int lower, int upper, int vip) {
        return new PriceTier[] {
                new PriceTier("VIP Soundcheck Package", "VIP", "Early entry, soundcheck access, signed tour poster", money(vip), 40),
                new PriceTier("Floor GA", "FLOOR", "Standing room in front of the stage", money(floor), 600),
                new PriceTier("Lower Bowl", "104", "Reserved seating, side and end stage", money(lower), 1800),
                new PriceTier("Upper Bowl", "312", "Reserved seating, full stage view", money(upper), 3200),
        };
    }

    private static PriceTier[] sportsTiers(int courtside, int club, int lower, int upper) {
        return new PriceTier[] {
                new PriceTier("Courtside", "CS", "Floor seats with in-seat service", money(courtside), 24),
                new PriceTier("Club Level", "C2", "Padded seats and club lounge access", money(club), 400),
                new PriceTier("Lower Level", "108", "Sideline and corner views", money(lower), 2400),
                new PriceTier("Upper Level", "220", "Best value seats", money(upper), 5200),
        };
    }

    private static PriceTier[] comedyTiers(int front, int orchestra, int balcony) {
        return new PriceTier[] {
                new PriceTier("Front Tables", "FT", "Table service. You may become part of the show", money(front), 60),
                new PriceTier("Orchestra", "ORCH", "Reserved seating", money(orchestra), 400),
                new PriceTier("Balcony", "BALC", "Reserved seating, upper level", money(balcony), 300),
        };
    }

    private static PriceTier[] familyTiers(int floor, int lower, int upper, int value) {
        return new PriceTier[] {
                new PriceTier("Floor Seats", "FLOOR", "Closest seats, includes a pre-show meet and greet", money(floor), 200),
                new PriceTier("Lower Level", "112", "Sideline views of the floor", money(lower), 2000),
                new PriceTier("Upper Level", "208", "Full view of the show", money(upper), 4000),
                new PriceTier("Family 4-Pack Seats", "318", "Best value seats for families", money(value), 3000),
        };
    }

    private static PriceTier[] theaterTiers(int premium, int orchestra, int mezzanine, int balcony) {
        return new PriceTier[] {
                new PriceTier("Premium Orchestra", "PO", "Center orchestra, rows A to H", money(premium), 120),
                new PriceTier("Orchestra", "ORCH", "Reserved orchestra seating", money(orchestra), 700),
                new PriceTier("Mezzanine", "MEZZ", "Front and rear mezzanine", money(mezzanine), 500),
                new PriceTier("Balcony", "BALC", "Upper balcony", money(balcony), 400),
        };
    }

    private static BigDecimal money(int dollars) {
        return new BigDecimal(dollars).setScale(2);
    }
}

# 🎟️ DumbTickets

**An event ticketing site that is insecure on purpose.**

DumbTickets looks like a big-brand ticket seller: a royal-blue header with mega menus, concerts, sports, theater and comedy across ten cities, interactive seat maps, Verified Resale, checkout with a hold timer and QR tickets in My Tickets. Underneath, it makes the mistakes real ticketing sites make. Its ticket codes are guessable, it lets you move someone else's ticket, it lets anyone sign up as an admin, it lists unreleased shows in its sitemap and it leaves its secrets in the code.

It is built by [Antihackers](https://antihackers.ai) as a safe target for security scanners, demos and learning.

> DumbTickets is not a real ticket seller. There are no real events, orders, payments or tickets. Every artist, team, venue, fan, key and password in this repo is made up, and none of the keys works anywhere.

## What it looks like

<table>
  <tr>
    <td width="50%"><img src="docs/screenshot-home.jpg" alt="The DumbTickets homepage with a concert hero"><br><b>Homepage.</b> The Loud Neighbors, selling fast, and a search bar for every city.</td>
    <td width="50%"><img src="docs/screenshot-event.jpg" alt="An event page with ticket listings next to an arena seat map"><br><b>Event page.</b> Hover a section for its price, and the sitemap will tell you about the shows that aren't on sale yet.</td>
  </tr>
  <tr>
    <td width="50%"><img src="docs/screenshot-my-tickets.jpg" alt="My Tickets with QR codes for two concerts"><br><b>My Tickets.</b> Ticket DT100001 is followed, unsurprisingly, by DT100002.</td>
    <td width="50%"><img src="docs/screenshot-category.jpg" alt="The Sports category page with four games"><br><b>Sports.</b> The Portland Possums, the Tacoma Tidepods and the rest of a league that doesn't exist.</td>
  </tr>
</table>

## Why it exists

Security tools are easy to judge when you know what they should find. DumbTickets gives you that: a realistic site with a published list of every planted problem.

- **If you sell tickets or run events:** this is what "we got hacked" usually looks like. Not a movie scene, just a guessable ticket number, a transfer button that doesn't check who's pressing it or a password left in a settings file. See what a scan of DumbTickets reports, then scan your own site.
- **If you build web apps:** every issue here is a pattern worth recognizing in your own code. Each one is small and easy to read.
- **If you work in security:** use it as a known-answer target to test a scanner, a workflow or a new hire. [PLANTED.md](PLANTED.md) is the answer key.

The name is a nod to Nathan Fielder's Dumb Starbucks: put "Dumb" in front, and nobody mistakes it for the real thing.

## What's wrong with it

15 planted issues, all listed in [PLANTED.md](PLANTED.md). A few favorites:

| Try this | What happens |
|---|---|
| Open `/t/DT100005`, then change the number | You see someone else's ticket: event, seat and name |
| Read `/sitemap.xml` | Four shows that haven't been announced yet |
| Sign up with an extra form field `isAdmin=true` | You're an admin, with the Box Office page to prove it |
| Post `recipientEmail=you@example.com` to `/tickets/1/transfer` | Pat's ticket is now yours |
| Upload event XML with `<!ENTITY x SYSTEM "file:///etc/hosts">` to the Box Office import | The server's files show up in the event description |
| Open `/actuator/env` | The database password, unmasked |
| Run checkout in a loop with `quantity=40` | The floor sells out to one person |

## Run it locally

You need Java 17. Maven comes with the repo.

```
./mvnw spring-boot:run
```

Then open http://localhost:8081. The server binds to `127.0.0.1`; set `PORT` or `BIND_ADDRESS` to change that. Data lives in an in-memory H2 database and resets on every restart.

Demo accounts:

| Email | Password | Notes |
|---|---|---|
| `pat.fanning@dumb.tickets` | `letmein123` | Fan with tickets to three events (one received as a transfer) |
| `jordan.rivera@dumb.tickets` | `tickets2026` | Fan with tickets to four events |
| `casey.morgan@dumb.tickets` | `casey-rules-77` | Fan selling tickets on resale |
| `box.office@dumb.tickets` | `Dumb0ps!2026` | Admin (Box Office, event import) |

**Public and scanner copies.** The weaknesses a stranger could abuse (ticket transfers, admin sign-up, the XML import, the Actuator endpoints and checkout using up inventory) only run when `LIVE_FLAWS=true`. `./mvnw spring-boot:run` sets it for local testing. The packaged jar starts with it off, so a public copy shows only the passive issues: headers, sitemap, guessable ticket codes, old packages and committed secrets. The scanner copy runs with it on and is reachable only from Antihackers scanner addresses.

```
./mvnw package
java -jar target/dumb-tickets-0.1.0.jar                    # public copy
LIVE_FLAWS=true java -jar target/dumb-tickets-0.1.0.jar    # scanner copy
```

## How it's built

| Path | What's there |
|---|---|
| `pom.xml`, `mvnw` | Java 17, Spring Boot 2.6.1 (Web, Thymeleaf, Data JPA, Actuator), H2, Log4j 2.14.1 and ZXing for QR codes |
| `src/main/java/tickets/dumb/web/` | Controllers for browsing, events, checkout, tickets, resale, accounts, gift cards, help and the Box Office |
| `src/main/java/tickets/dumb/service/` | Ticket codes, QR codes, the XML event import, the fake payment gateway and the demo data seeder |
| `src/main/java/tickets/dumb/model/` | Events, venues, artists, price tiers, tickets, transfers, resale listings and users |
| `src/main/java/tickets/dumb/LiveFlaws.java` | The `LIVE_FLAWS` switch |
| `src/main/resources/templates/` | Thymeleaf pages, the shared layout and the seat map |
| `src/main/resources/static/` | Styles, scripts for the seat map, hero and menus, icons and the event photos |
| `src/main/resources/application.properties` | Server, database and Actuator settings, each with something it shouldn't have |
| `images/photos.json`, `IMAGE_PROMPTS.md` | The prompts the event photos were generated from |
| `docs/` | The screenshots used in this README |
| `PLANTED.md` | Every planted issue and how to see it |

Checkout only pretends to charge a card. Nothing you type leaves your machine.

## Ground rules

- **Scan it, break it, learn from it.** That's what it's for. The live demo site is fair game for scanners and manual testing.
- **Don't reuse the weaknesses.** Nothing here is a pattern to copy into a real site.
- **Found a real problem?** If you find something that affects real people or systems, and not just the planted issues, tell us at [antihackers.ai](https://antihackers.ai).

## About Antihackers

[Antihackers](https://antihackers.ai) puts AI hackers to work on your side. They attack your websites, apps, APIs and code the way a real hacker would, find the weak spots first, and explain each one in plain words with how to fix it. DumbTickets is one of a family of "Dumb" sample businesses we built to show what they find.

**Want to know what they would find on yours? [Point our AI hackers at your own site](https://antihackers.ai) before someone else does.**

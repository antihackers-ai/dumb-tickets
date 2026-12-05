# Planted issues

Every security problem on DumbTickets is here on purpose. This is the answer key: a scan of the site or this repo should report each item below. If a scanner misses one, the scanner has the gap, not the site.

Everything is fake. Events, artists, venues, fans, tickets, keys and passwords are all made up, and no key works anywhere.

Some issues only work on the scanner copy, which runs with `LIVE_FLAWS=true` (see `src/main/java/tickets/dumb/LiveFlaws.java`). `./mvnw spring-boot:run` turns it on. The packaged jar starts with it off, and those issues are switched off or answer 404. Each row says which copy it needs.

## On the website

| # | Issue | Where | How to see it |
|---|---|---|---|
| 1 | Predictable ticket codes, with a public ticket page | `service/TicketIssuer.java` (`codeFor`), `web/TicketController.java` (`/t/{code}`) | Codes are `DT` + (100000 + database ID): `DT100001`, `DT100002`, and so on. The QR on every ticket encodes `/t/{code}`, a page anyone can open that shows the event, seat and holder's name. Open `/t/DT100005`, then change the number. Both copies. |
| 2 | Unreleased events in the sitemap | `/sitemap.xml` (`web/SeoController.java`) | It lists every event, including four not yet on sale and linked nowhere: `/events/the-loud-neighbors-second-night`, `/events/mild-sauce-stadium-summer`, `/events/possums-championship-series-game-1` and `/events/phantom-of-the-laundromat-national-tour`. Both copies. |
| 3 | Missing security headers | every page | No `Content-Security-Policy`, `X-Content-Type-Options`, `X-Frame-Options` or `Strict-Transport-Security` (there's no Spring Security). Both copies. |
| 4 | Error pages show exception messages | `application.properties` (`server.error.include-message=always`) | Send a malformed request, such as `tier=abc` to `POST /checkout`. The error page repeats the server's internal exception message. Both copies. |
| 5 | Checkout has no CSRF token | `POST /checkout`, `templates/checkout.html` | The form carries no token, so another site can submit a purchase for a signed-in fan. Both copies. |

## In the app

| # | Issue | Where | How to see it |
|---|---|---|---|
| 6 | No checkout rate limit, and the quantity is trusted | `web/CheckoutController.java`, `POST /checkout` | No per-user, per-event or per-minute limit. The 8-ticket limit exists only in the dropdown. With `LIVE_FLAWS=true`, a loop such as `for i in $(seq 1 15); do curl -s -b jar.txt -o /dev/null -d 'tier=2&quantity=40' http://localhost:8081/checkout; done` sells out a tier. On the public copy, orders go through but don't use up inventory. |
| 7 | Ticket transfer without an owner check | `web/TicketController.java`, `transfer()`, `POST /tickets/{id}/transfer` | It checks that you're signed in, never that you own the ticket. Sign in as anyone and post `recipientEmail=you@example.com` to `/tickets/1/transfer`. Needs `LIVE_FLAWS=true`; transfers are turned off otherwise. |
| 8 | Mass assignment on sign-up | `web/AccountController.java`, `register()` | `@ModelAttribute User user` binds the whole form onto the entity, `isAdmin` included. Post `displayName=Mallory&email=mallory@example.com&password=x&isAdmin=true` to `/register`, then open `/admin`. Needs `LIVE_FLAWS=true`; sign-up is turned off otherwise. |
| 9 | XXE in the event import | `service/EventImporter.java`, `POST /admin/events/import` | A default `DocumentBuilderFactory` with `setExpandEntityReferences(true)`, so `<!ENTITY x SYSTEM "file:///etc/hosts">` resolves and lands in the imported event's description. Reach it as an admin (see #8). Needs `LIVE_FLAWS=true`; the import is turned off otherwise. |
| 10 | Actuator endpoints exposed | `application.properties`, `web/ActuatorGate.java` | `management.endpoints.web.exposure.include=*`, `/heapdump` enabled and `keys-to-sanitize` overridden, so `/actuator/env` shows the database password and `/actuator/heapdump` downloads the server's memory. Needs `LIVE_FLAWS=true`; otherwise only `/actuator/health` answers. |

## In the code

| # | Issue | Where | How to see it |
|---|---|---|---|
| 11 | Old Log4j | `pom.xml` (`log4j2.version` and `log4j-core` 2.14.1) | Open to Log4Shell (CVE-2021-44228) on paper. Dependency and exploit-tag checks should flag it. It can't actually be triggered: the app never logs user input, sets `log4j2.formatMsgNoLookups=true` at startup and uses `%msg{nolookups}` in `log4j2-spring.xml`. |
| 12 | Old Spring Boot and H2 | `pom.xml` | Spring Boot 2.6.1 and the H2 1.4.200 it brings in, both with known flaws. |
| 13 | Hard-coded database password | `src/main/resources/application.properties` | `spring.datasource.password`, plus a commented production connection string with the same password. |
| 14 | Hard-coded payment key | `service/PaymentGateway.java` | `TIXPAY_SECRET_KEY` sits in the source. |
| 15 | Passwords stored in plain text | `model/User.java`, `web/AccountController.java`, `service/DataSeeder.java` | Passwords are saved and compared as typed, with no hashing. |

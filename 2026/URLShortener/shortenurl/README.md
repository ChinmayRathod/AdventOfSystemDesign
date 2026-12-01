# URL shortener

A hands-on implementation of the URL shortener challenge from [Advent of System Design](https://www.devmaxx.dev/advent). This project is a local Java 17 and Spring Boot Web MVC application with file-backed H2 storage.

## Run locally

Install JDK 17, then run these commands from this folder.

```powershell
.\gradlew.bat test
.\gradlew.bat bootRun
```

On macOS or Linux, use `./gradlew` in place of `.\gradlew.bat`. Open [http://localhost:8080/](http://localhost:8080/) to create a link in the browser. The H2 database is saved as `shortenurl.mv.db` in the working directory and survives application restarts. Run the application from this folder to use the same database each time.

## What you can do

- Create a short link for an HTTP or HTTPS destination with a permanent (301) or temporary (302) redirect. Creating the same destination with the same redirect status returns its existing code.
- Visit the short URL to redirect to its destination. Unknown codes return 404.
- View a link's saved click count, the total number of redirects, and the five destinations with the most saved clicks. The browser page refreshes counts every two seconds.

Click counting runs in a background worker and is best effort. A redirect may succeed before its count appears, and pending clicks can be lost if the application stops.

## HTTP API

| Request | Purpose |
| --- | --- |
| `POST /links` | Create or reuse a link. Send JSON such as `{"destination":"https://example.com/page","redirectStatus":302}`. A new link returns 201, and a reused link returns 200. The response includes `code` and `shortUrl`. Omit `redirectStatus` to use 302. |
| `GET /{code}` | Redirect with the saved 301 or 302 status. |
| `GET /links/{code}/stats` | Return `code` and `clickCount`. |
| `GET /analytics/summary` | Return `totalRedirects` and `topDestinations`. |

## Phases

| Phase | Scope | Status |
| --- | --- | --- |
| Phase 1 | Local link creation, redirection, click counts, and browser page | Implemented |
| Later phases | Regional scaling, multi-region recovery, and enterprise features | |

Database changes live in `src/main/resources/sql/` and are tracked so they run once per database. Feature decisions and technical details are in the [`knowledge base`](knowledge%20base/) folders.

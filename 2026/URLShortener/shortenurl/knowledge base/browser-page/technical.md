# Browser page

## Current implementation

`src/main/resources/static/index.html` is served by Spring Boot and calls the creation and stats endpoints.

## Proposed design

The form submits the destination and redirect status to POST /links and displays the returned URL. Every two seconds, the page reads GET /analytics/summary and, when a link is selected, GET /links/{code}/stats. The table renders destination text as text content.

## Verification

The browser page returned HTTP 200 at / and /index.html after the redirect path was limited to alphanumeric codes. Interactive browser verification of the new polling and table remains.

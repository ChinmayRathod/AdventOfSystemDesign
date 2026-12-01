# Browser page

## Current implementation

`src/main/resources/static/index.html` is served by Spring Boot and calls the creation and stats endpoints.

## Proposed design

The form submits the destination and redirect status to POST /links, displays the returned URL, and refreshes the saved count through GET /links/{code}/stats.

## Verification

The browser page returned HTTP 200 at / and /index.html after the redirect path was limited to alphanumeric codes. Manual browser form and count refresh checks remain.

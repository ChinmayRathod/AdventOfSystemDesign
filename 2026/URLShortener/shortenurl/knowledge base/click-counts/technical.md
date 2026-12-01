# Click counts

## Current implementation

`ClickCounter` queues successful redirects in a bounded in-memory queue. Its background worker updates `links.click_count` through `LinkRepository`. `LinkController` serves GET /links/{code}/stats and GET /analytics/summary. The summary sums all saved counts and groups the top five by destination.

## Proposed design

The queue holds up to 10,000 pending clicks. A full queue or failed database update drops an increment. The saved total is updated atomically in H2.

## Verification

Three live 302 requests produced a saved count of three on 2026-12-02. The count remained three after an app restart. The live summary endpoint returned a total of eight redirects and four destination rows. Pausing the worker remains unverified.

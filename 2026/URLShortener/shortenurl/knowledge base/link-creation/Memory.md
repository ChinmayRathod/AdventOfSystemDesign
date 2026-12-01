# Link creation

## Status

Implemented for the first local release.

## Decisions

A local user can shorten an HTTP(S) URL and keep the link across restarts. Snowflake generates the numeric ID and Base62 encodes it.

Use file-backed H2 for Phase 1. Add each database change as a new numbered migration under `src/main/resources/sql/`.

Creating the same destination with the same redirect status reuses its existing short code. A different redirect status gets its own code. Existing duplicates are consolidated under the oldest code and their saved click counts are combined.

## Next step

Confirm whether old duplicate short codes need to keep redirecting after cleanup.

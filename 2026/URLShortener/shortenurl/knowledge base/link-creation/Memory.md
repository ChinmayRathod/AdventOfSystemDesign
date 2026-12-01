# Link creation

## Status

Implemented for the first local release.

## Decisions

A local user can shorten an HTTP(S) URL and keep the link across restarts. Snowflake generates the numeric ID and Base62 encodes it.

Use file-backed H2 for Phase 1. Add each database change as a new numbered migration under `src/main/resources/sql/`.

## Next step

Verify the creation and restart flow with the running application.

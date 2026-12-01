# Link creation

## Current implementation

The entry point is `src/main/java/com/design/shortenurl/ShortenurlApplication.java`. `LinkController` handles POST /links, `LinkService` validates destinations and creates Snowflake/Base62 codes, and `LinkRepository` saves mappings in file-backed H2. `SqlMigrationRunner` applies numbered scripts from `src/main/resources/sql/`.

## Proposed design

`POST /links` accepts the destination and redirect type. `LinkService` first looks up an exact destination and redirect-status match. It returns HTTP 200 with the saved code for a match and HTTP 201 for a new mapping. A unique database index on destination and redirect status protects concurrent creation. A conflicting insert re-reads the saved mapping. Migration 003 combines counts on the oldest matching link and removes later duplicates. Migration 004 adds the unique index. Migrations are recorded in `schema_migrations`.

## Verification

The Gradle test suite and focused link-reuse test passed on 2026-12-02. The focused test verifies code reuse, preserved click count, and a distinct code for 301 versus 302. A live repeated POST returned the saved code `1QKoOEN3Q`. Migration 003 removes later duplicate rows, so their old short codes cease to resolve. This needs a product decision if any of those codes were shared.

# Link creation

## Current implementation

The entry point is `src/main/java/com/design/shortenurl/ShortenurlApplication.java`. `LinkController` handles POST /links, `LinkService` validates destinations and creates Snowflake/Base62 codes, and `LinkRepository` saves mappings in file-backed H2. `SqlMigrationRunner` applies numbered scripts from `src/main/resources/sql/`.

## Proposed design

`POST /links` accepts the destination and redirect type. The single local worker generates an ID and inserts a unique code, destination, and status before returning the short URL. The schema has a uniqueness constraint. Migrations are recorded in `schema_migrations`.

## Verification

The Gradle test suite passed on 2026-12-02, including application startup and migration execution. A live POST created code `1QKoOEN3Q`; its mapping remained available after an app restart. A malformed JSON request returned 400. Semantic invalid destination input remains to be checked.

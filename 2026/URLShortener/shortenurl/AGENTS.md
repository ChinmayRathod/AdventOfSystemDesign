# URL shortener project instructions

## Project context

Phase 1 is a local Java 17 and Spring Boot Web MVC demo. Use file-backed H2 so saved links and click counts survive app restarts. The repository currently contains the Gradle scaffold and a context-load test. Regional scaling, multi-region recovery, and enterprise features follow the local release. [Project roadmap](https://chatgpt.com/space/page_108ab51502c48191b37c0d5a8057513e)

## Feature index

- Link creation ([Memory](<knowledge base/link-creation/Memory.md>), [Technical details](<knowledge base/link-creation/technical.md>))
- Redirection ([Memory](<knowledge base/redirection/Memory.md>), [Technical details](<knowledge base/redirection/technical.md>))
- Click counts ([Memory](<knowledge base/click-counts/Memory.md>), [Technical details](<knowledge base/click-counts/technical.md>))
- Browser page ([Memory](<knowledge base/browser-page/Memory.md>), [Technical details](<knowledge base/browser-page/technical.md>))

## SQL migrations

- Store incremental schema and data changes in `src/main/resources/sql/`. Keep previous migration files intact. Add a new file for each change, including corrections.
- Use `V_<PHASE_NUMBER>_<FILE_NUMBER>_<TABLE_NAME>_DDL_<TABLE_FILE_NUMBER>.sql` for schema changes and the same pattern with `DML` for data changes. Use three digits for each number and uppercase snake case for table names. Examples are `V_001_001_LINKS_DDL_001.sql` and `V_001_002_LINKS_DML_002.sql`.
- Start the file number at 001 in each phase and assign it uniquely across the phase. The trailing number increases for each table across migrations. Apply scripts in phase and file number order. When wiring H2, track applied migrations so starting the application again preserves existing data.

## Code structure and style

- Organize Java code under `com.design.shortenurl` in packages such as `controller`, `service`, `repository`, `model`, `dto`, and `config` as needed. Controllers handle HTTP, services enforce business rules, and repositories handle persistence.
- Follow clean code principles. Give classes and methods one clear responsibility, use descriptive names, and reuse existing logic. Follow Java naming conventions with lowercase package names, UpperCamelCase types, lowerCamelCase methods and variables, and UPPER_SNAKE_CASE constants.
- Add comments where they explain a design reason, invariant, or subtle behavior. Let routine code explain itself through names and structure.

## Maintenance

Use the [maintain-knowledge-base skill](skills/maintain-knowledge-base/SKILL.md) exclusively to create, edit, rename, or delete this file and the feature documents. Read each feature's `Memory.md` for decisions and `technical.md` for implementation details and checks.

# AGENTS.md

## Project

Parliament Browser Evolved: Java 11 / Maven web application for browsing Bundestag debates from the 19th electoral term onwards (Spark Java, FreeMarker, MongoDB, DUUI/UIMA NLP, d3/three.js, LaTeX export). It is an archived course project (Goethe University Frankfurt, Programmierpraktikum, winter term 2023/24, group Project_002_02). No further development is planned.

## Build and run

- Build: `mvn clean install` (add `-DskipTests` to skip tests). Some dependencies are resolved from course repositories configured in `pom.xml`; the build can fail if those are no longer reachable.
- Run: start `Main` (`src/main/java/Main.java`) from the project root. It shows a console menu (NLP, MdB import, speech scraping, open browser, exit). The web server serves on `localhost:8080`.
- Requirements: JDK 11+, a local MongoDB, `pdflatex` for the LaTeX export.

## Configuration and secrets

- Database settings: `src/main/resources/database_config/ConfigFile.txt`, read via a path relative to the working directory.
- The committed password is the placeholder `CHANGE_ME`. Real credentials must never be committed; keep local values out of Git.

## Layout

- `src/main/java/data/api`: interfaces; `data/impl`: implementations; `data/importing`: XML import and scrapers; `data/types`: enums
- `src/main/java/database`: MongoDB connection and data access
- `src/main/java/helper`: XML, role and progress helpers; `helper/nlp`: NLP; `helper/rest`: Spark routes
- `src/main/java/latex`: LaTeX export, writes to `src/main/resources/templates/output/` (contents are git-ignored, `.gitkeep` keeps the folder)
- `src/main/resources/templates`: FreeMarker templates and assets
- `docs/`: diagrams, documentation, mockups, Swagger files, promo video

## Conventions

- Javadoc and user-facing console and UI text are in German; keep that language in new comments and messages.
- Every data type has an interface in `data.api` and an implementation in `data.impl`; new types follow the same split.
- Routes are registered in `helper/rest/RestHandler.java`; templates are FreeMarker `.ftl` files.
- Build output (`target/`), IDE files (`.idea/`, `*.iml`) and LaTeX export output are not versioned.

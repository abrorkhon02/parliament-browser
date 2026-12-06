# Parliament Browser Evolved

Projekt aus dem Programmierpraktikum an der Goethe-Universität Frankfurt (Texttechnology Lab, Wintersemester 2023/24).

Parliament Browser Evolved is a web application for searching, analysing and visualising debates of the German Bundestag from the 19th electoral term onwards. A Java backend (Spark Java, FreeMarker, MongoDB) imports and analyses the parliamentary protocols and serves a browser frontend with search, charts and LaTeX export.

## Context

The application is the final team project of the Programmierpraktikum (group Project_002_02) at the Text Technology Lab, Goethe University Frankfurt, winter term 2023/24. It was built by a team of four.

The course provided a MongoDB server and the base libraries (Bundestag insight data model, DUUI/UIMA). That server is no longer available. To run the application, a local MongoDB instance is required, and the data has to be imported again through the console menu (see Setup).

## Features

- Scraping and import of Bundestag plenary protocols (XML) and MdB master data (Stammdaten) into MongoDB, including speaker images.
- NLP analysis of speeches (tokens, sentences, sentiment, named entities) through the TTLab DUUI/UIMA stack.
- Speech and speaker views, with sentiment information per speech and sentence.
- Generic search over speeches and members of parliament.
- Dashboard with d3 and three.js visualisations and a time filter.
- User login, user management, and role and rights management with feature-based access checks.
- Adding and editing speeches in the frontend, and loading further protocol XML files through the frontend.
- LaTeX export of speeches and sessions with a live preview.
- REST routes, documented with Swagger/OpenAPI in `docs/swagger_documentation/`.

## Tech stack

- Java 11 (see `pom.xml`), Maven
- Spark Java with FreeMarker templates
- MongoDB (`mongodb-driver-sync`)
- DUUI (Docker Unified UIMA Interface), UIMA, uimaFIT, TextImager types
- jsoup, Jackson, Gson, jBCrypt
- Frontend: FreeMarker, JavaScript, CSS, d3, three.js
- LaTeX (`pdflatex`) for the export

## Project structure

- `src/main/java`: backend source code
  - `Main.java`: entry point with the console menu and web server start
  - `data/api`: interfaces for the data model and handlers
  - `data/impl`: implementations of the data model (speakers, speeches, sessions, users, roles, features)
  - `data/importing`: XML import and scraping of protocols, speakers and images
  - `data/types`: enums such as user roles
  - `database`: MongoDB connection handling and data access
  - `helper`: XML, role and progress helpers
  - `helper/nlp`: NLP processing through DUUI
  - `helper/rest`: Spark routes
  - `latex`: LaTeX export
- `src/main/resources`: FreeMarker templates and static assets (`templates/`), database config (`database_config/`), speaker master data and the protocol DTD
- `docs/`: UML diagram, Gantt chart, project documentation, user manual, mockups, Swagger documentation and promo video

## Setup

Requirements:

- JDK 11 or newer (the project compiles with source and target level 11)
- Maven
- A running MongoDB instance
- A LaTeX distribution with `pdflatex` (MiKTeX or TeX Live) for the export
- A modern web browser

Steps:

1. Clone the repository.
2. Adjust `src/main/resources/database_config/ConfigFile.txt` to the local MongoDB instance:

   ```
   remote_host = localhost
   remote_database = parliament_browser
   remote_user = YOUR_USER
   remote_password = CHANGE_ME
   remote_port = 27017
   remote_collection = insight
   ```

   The file in the repository contains the original course server settings with a placeholder password. The file is read relative to the working directory, so the application has to be started from the project root.
3. Build with `mvn clean install`.
4. Run the `Main` class (from the IDE, or with a Maven exec setup of choice).
5. The console menu offers:
   1. Start the NLP process
   2. Start the MdB XML import
   3. Start scraping and parsing of the speeches
   4. Open the website in the browser
   5. Exit

   On a fresh database, the import options run first. Option 4 opens the application; if the browser does not open, enter `localhost:8080`.
6. Use the login for the extended features, such as editing speeches and managing user rights.

## Team and contributions

Areas of work as visible in the git history and commit messages:

- Abrorkhon Azimov: project setup and restructuring, speech and image scraper, login page, admin panel and user rights management, speech display, generic search, loading speeches through the frontend, dashboard and speaker page, LaTeX live preview, adding and editing speeches with role checks, console menu, diagrams, documentation and promo video.
- Noah Stein: initial project structure and `pom.xml`, MongoDB connection handler and data manager, data model interfaces and implementations, XML parsing of master data and protocols, NLP integration in `Main`, speech display sentences and sentiment.
- Kai Zhang: RESTful routes, d3 visualisations, dashboard time filter, speaker page, FreeMarker templates for dashboard, navigation and topbar.
- Marius Kurth: XML scraping, LaTeX export function and the LaTeX templates.

Giuseppe Abrami (course lecturer) provided the initial template commit.

## Documentation and media

- [Project documentation](docs/dokumentation/Projektdoku.pdf)
- [User manual](docs/dokumentation/Benutzerhandbuch.pdf)
- [UML diagram](docs/diagramme/ParliamentBrowserUML.pdf) and [Gantt chart](docs/diagramme/Gantt-Diagramm.png)
- [Mockups](docs/mockups/)
- [Swagger documentation](docs/swagger_documentation/)
- [Promo video](docs/Promo_Parliament_Browser_2_2.mp4)

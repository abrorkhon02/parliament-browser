# Parliament Browser Evolved

Der Parliament Browser Evolved ist eine fortschrittliche Webanwendung, entwickelt um Parlamentsdebatten des Deutschen Bundestages ab der 19. Wahlperiode zu durchsuchen, zu analysieren und zu visualisieren. Das System besteht aus einem Java-Backend und einem JavaScript-Frontend.

## Systemvoraussetzungen

- **Java Runtime Environment (JRE)**: Für das Backend erforderlich.
- **IntelliJ IDEA** oder eine ähnliche IDE: Empfohlen für die Entwicklung.
- **Moderner Webbrowser**: Für das Frontend notwendig.
- **MiKTeX**: Notwendig für den Export von Debatten in LaTeX-Dokumente.

## Installation und Setup

### Backend-Setup

1. Klone das Projekt-Repository.
2. Öffne das Backend-Projekt in IntelliJ IDEA oder einer anderen IDE.
3. Führe `mvn clean install` aus, um die notwendigen Abhängigkeiten zu installieren.
4. Starte das Backend mit der `Main`-Klasse.

### Datenbank-Setup
1. ConfigFile.txt (main/resources/database_config/ConfigFile.txt) ist für MongoDB Connection zuständig.
Die Datenbank Connectionsdetails befinden sich dort.

### MiKTeX-Installation

- Besuche die [offizielle MiKTeX-Webseite](https://miktex.org) und folge den Installationsanweisungen.

## Kernfunktionen

- **Datenimport und -analyse**: Automatisches Einlesen und Analyse von Parlamentsdebatten mittels Natural Language Processing.
- **Visualisierung und Abfrage**: Umfangreiche Visualisierungen und eine generische Suchfunktion für Debatten und Abgeordnete.
- **Administration und Zugriffsmanagement**: Benutzeranmeldung, -verwaltung und ein detailliertes Rechte- und Gruppenmanagement.
- **Exportfunktionen**: Export von Parlamentsdebatten in LaTeX mit Live-Vorschau.

## Benutzung

- Öffne das Frontend im Browser und navigiere durch die verschiedenen Funktionen der Anwendung. Wenn der Browser nicht automatisch geöffnet wurde
(nach dem Start von Main.java), dann gebe localhost:8080 ein.
Stelle sicher dass die Option "3. Webseite im Browser öffnen" ausgewählt wurde
- Nutze die Anmeldung für erweiterte Funktionen wie die Bearbeitung von Debatten oder das Management von Benutzerrechten.

import data.impl.AbgeordnetenImpl;
import data.impl.RedeImpl;
import data.impl.SitzungImpl;
import data.importing.AbgeordnetenImport;
import data.importing.RedenImport;
import data.importing.RedenScraper;
import database.MongoDBDataManager;
import helper.nlp.NLPHandler;
import helper.rest.RestHandler;
import database.MongoDBConnectionHandler;
import org.bson.Document;

import java.awt.*;
import java.net.URI;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;
import java.util.Set;


/**
 * Hauptklasse des Parliament Browsers.
 * Diese Klasse initialisiert die Verbindung zur MongoDB, den Datenmanager,
 * und den NLPHandler. Sie bietet eine einfache Konsolenbenutzeroberfläche,
 * um verschiedene Aktionen wie den Start des NLP-Prozesses, den Import von
 * Abgeordnetendaten und das Öffnen der Webanwendung im Browser zu steuern.
 *
 * @author Abrorkhon Azimov
 */
public class Main {

    /**
     * Hauptmethode des Programms.
     * Stellt die Hauptbenutzerschnittstelle bereit und verarbeitet Benutzereingaben
     * für verschiedene Aktionen: Start des NLP-Prozesses, Import von Abgeordneten,
     * Öffnen der Webseite und Beenden des Programms.
     *
     * @param args Argumente der Kommandozeile (nicht verwendet).
     * @throws Exception Wird geworfen, wenn eine Ausnahme während der Ausführung auftritt.
     */
    public static void main(String[] args) throws Exception {

        System.out.println("Seid gegrüßt");
        MongoDBConnectionHandler connectionHandler = new MongoDBConnectionHandler();
        MongoDBDataManager dataManager = new MongoDBDataManager(connectionHandler);
        NLPHandler nlpHandler = new NLPHandler(dataManager);

        Scanner scanner = new Scanner(System.in);
        int choice;

        do {
            System.out.println("\nWähle eine Option:");
            System.out.println("1. NLP Prozess starten");
            System.out.println("2. Abgeordneten XML-Import starten");
            System.out.println("3. Die Reden Scraping & Parsing anfangen");
            System.out.println("4. Webseite im Browser öffnen");
            System.out.println("5. Beenden");
            System.out.print("Auswahl: ");
            choice = scanner.nextInt();

            switch (choice) {
                case 1:
                    // Careful there buddy
                    System.out.println("NLP Prozess wurde mit einer Beispielrede gestartet... es kann sich nur um Stunden handeln...");
                    nlpHandler.setupDUUIPipeline();
                    nlpHandler.processAllSpeeches(1);
                    System.out.println("NLP Prozess erfolgreich O.O");
                    break;
                case 2:
                    System.out.println("Abgeordneten Collection wird geleert (Collection.Abgeordnete) und Parsing fängt an.");
                    importAbgeordnete(dataManager);
                    break;
                case 3:
                    System.out.println("Reden Collection wird geleert (Collection.Reden) und Scraping mit Parsing fängt an. " +
                            "\nDies kann ein bisschen dauern");
                    importReden(dataManager);
                    break;
                case 4:
                    RestHandler restHandler = new RestHandler();
                    try {
                        restHandler.init(dataManager);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                    openWebPage("http://localhost:8080/login");
                    break;
                case 5:
                    System.out.println("Programm wird beendet...");
                    break;
                default:
                    System.out.println("Ungültige Eingabe. Bitte erneut versuchen.");
            }
        } while (choice != 4);
        connectionHandler.close();
        scanner.close();
    }

    /**
     * Löscht die "Abgeordneten" Collection aus der MongoDB.
     * Diese Methode soll die vorhandene Collection von Abgeordneten in der MongoDB-Datenbank leeren,
     * um eine saubere Basis für den neuen Import der Abgeordnetendaten zu schaffen.
     *
     * @param dataManager Der DataManager, der für die Interaktion mit der MongoDB zuständig ist.
     */
    private static void dropAbgeordnetenCollection(MongoDBDataManager dataManager) {
        try {
            dataManager.dropCollection("Abgeordnete2");
            System.out.println("Die Collection 'Abgeordnete' wurde erfolgreich geleert.");
        } catch (Exception e) {
            System.out.println("Ein Fehler ist beim Leeren der Collection aufgetreten: " + e.getMessage());
        }
    }

    /**
     * Importiert Abgeordnetendaten aus einer XML-Quelle.
     * Diese Methode importiert Abgeordnetendaten und fügt sie in die MongoDB-Datenbank ein.
     * Der Importprozess wird über eine Instanz von {@link AbgeordnetenImport} gesteuert.
     *
     * @param dataManager Der DataManager, der für die Interaktion mit der MongoDB zuständig ist.
     */
    private static void importAbgeordnete(MongoDBDataManager dataManager) {
        dropAbgeordnetenCollection(dataManager);
        System.out.println("Abgeordneten Import startet...");
        AbgeordnetenImport abgeordnetenImport = new AbgeordnetenImport();
        Set<AbgeordnetenImpl> abgeordnetenSet;
        try {
            abgeordnetenSet = abgeordnetenImport.importAbgeordnete();
            if (abgeordnetenSet.isEmpty()) {
                System.out.println("Keine Abgeordneten importiert. Der Import ist fehlgeschlagen.");
            } else {
                System.out.println("Abgeordneten erfolgreich geparsed.");
                dataManager.addAbgeordnete(abgeordnetenSet);
                System.out.println("Abgeordneten erfolgreich in die hochgeladen.");
            }
        } catch (Exception e) {
            System.out.println("Ein Fehler ist beim Importieren aufgetreten: " + e.getMessage());
        }
    }

    /**
     * Löscht die "Reden" Collection aus der MongoDB.
     * Diese Methode soll die vorhandene Collection von Reden in der MongoDB-Datenbank leeren,
     * um eine saubere Basis für den neuen Import der Rededaten zu schaffen.
     *
     * @param dataManager Der DataManager, der für die Interaktion mit der MongoDB zuständig ist.
     */
    private static void dropRedenCollection(MongoDBDataManager dataManager) {
        try {
            dataManager.dropCollection("Reden");
            System.out.println("Die Collection 'Reden' wurde erfolgreich geleert.");
        } catch (Exception e) {
            System.out.println("Ein Fehler ist beim Leeren der Collection aufgetreten: " + e.getMessage());
        }
    }

    /**
     * Importiert Reden aus dem Bundestag in die MongoDB-Datenbank.
     *
     * @param dataManager Der MongoDBDataManager, der für den Zugriff auf die Datenbank verwendet wird.
     * @throws Exception Wenn ein Fehler beim Importieren der Reden auftritt.
     */
    private static void importReden(MongoDBDataManager dataManager) throws Exception {
        dropRedenCollection(dataManager);

        System.out.println("Scraping von Reden startet...");

        String url20 = "https://www.bundestag.de/ajax/filterlist/de/services/opendata/866354-866354";
        String url19 = "https://www.bundestag.de/ajax/filterlist/de/services/opendata/543410-543410";

        java.util.List<String> xmlLinkList20 = RedenScraper.bundestagXmlLinkScraper(url20);
        java.util.List<String> xmlLinkList19 = RedenScraper.bundestagXmlLinkScraper(url19);

        int bundestagProtocolsCount = xmlLinkList20.size() + xmlLinkList19.size();

        RedenImport redenImport = new RedenImport();
        for (int i = 0; i < bundestagProtocolsCount; i++) {
            redenImport.importReden(Collections.singletonList(xmlLinkList19.get(i)));
            redenImport.importReden(Collections.singletonList(xmlLinkList20.get(i)));

            for (RedeImpl rede : redenImport.getRedeList()) {
                Document redeDoc = rede.toDoc();
                dataManager.getDatabase().getCollection("Reden").insertOne(redeDoc);
            }
        }
        System.out.println("Reden in die DB hochladen erfolgreich");
    }

    /**
     * Öffnet eine angegebene URL im Webbrowser.
     * Diese Methode versucht, die Standard-Desktop-Browsing-Funktionalität zu verwenden,
     * um eine gegebene URL im Webbrowser des Benutzers zu öffnen.
     *
     * @param url Die URL der Webseite, die im Browser geöffnet werden soll.
     */
    private static void openWebPage(String url) {
        try {
            Desktop desktop = Desktop.isDesktopSupported() ? Desktop.getDesktop() : null;
            if (desktop != null && desktop.isSupported(Desktop.Action.BROWSE)) {
                desktop.browse(new URI(url));
                System.out.println("Webseite wird im Browser geöffnet: " + url);
            }
        } catch (Exception e) {
            System.out.println("Ein Fehler ist beim Öffnen der Webseite aufgetreten: " + e.getMessage());
        }
    }
}

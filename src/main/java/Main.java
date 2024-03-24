import data.impl.AbgeordnetenImpl;
import data.importing.AbgeordnetenImport;
import database.MongoDBDataManager;
import helper.nlp.NLPHandler;
import helper.rest.RestHandler;
import database.MongoDBConnectionHandler;
import org.bson.Document;

import java.awt.*;
import java.io.IOException;
import java.net.URI;
import java.util.Scanner;
import java.util.Set;

public class Main {
    public static void main(String[] args) throws Exception {

        System.out.println("Seid gegrüßt");
        MongoDBConnectionHandler connectionHandler = new MongoDBConnectionHandler();
        MongoDBDataManager dataManager = new MongoDBDataManager(connectionHandler);
        NLPHandler nlpHandler = new NLPHandler(dataManager);

        Scanner scanner = new Scanner(System.in);
        int choice;

        do {
            System.out.println("\nWähle eine Option:");
            System.out.println("1. NLP Prozess starten (Platzhalter)");
            System.out.println("2. Abgeordneten XML-Import starten");
            System.out.println("3. Webseite im Browser öffnen");
            System.out.println("4. Beenden");
            System.out.print("Auswahl: ");
            choice = scanner.nextInt();

            switch (choice) {
                case 1:
                    // Careful there buddy
                    System.out.println("NLP Prozess wurde mit einer Beispielrede gestartet... es kann sich nur um Stunden handeln...");
                    nlpHandler.setupDUUIPipeline();
                    nlpHandler.processAllSpeeches(1);
                    break;
                case 2:
                    // importAbgeordnete(dataManager);
                    System.out.println("Abgeordneten Import ist by default ausgeschaltet, um die Daten in der DB nicht zu vermischen.");
                    break;
                case 3:
                    RestHandler restHandler = new RestHandler();
                    try {
                        restHandler.init(dataManager);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                    openWebPage("http://localhost:8080/login");
                    break;
                case 4:
                    System.out.println("Programm wird beendet...");
                    break;
                default:
                    System.out.println("Ungültige Eingabe. Bitte erneut versuchen.");
            }
        } while (choice != 4);
        connectionHandler.close();
        scanner.close();
    }

    private static void importAbgeordnete(MongoDBDataManager dataManager) {
        AbgeordnetenImport abgeordnetenImport = new AbgeordnetenImport();
        Set<AbgeordnetenImpl> abgeordnetenSet;
        try {
            abgeordnetenSet = abgeordnetenImport.importAbgeordnete();
            if (abgeordnetenSet.isEmpty()) {
                System.out.println("Keine Abgeordneten importiert. Der Import ist fehlgeschlagen.");
            } else {
                System.out.println("Abgeordneten erfolgreich importiert.");
            }
        } catch (Exception e) {
            System.out.println("Ein Fehler ist beim Importieren aufgetreten: " + e.getMessage());
        }
    }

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

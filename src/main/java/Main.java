import data.impl.AbgeordnetenImpl;
import data.importing.AbgeordnetenImport;
import database.MongoDBConnectionHandler;
import database.MongoDBDataManager;
import com.mongodb.client.model.Filters;
import org.bson.Document;

import java.io.IOException;
import java.util.Set;

public class Main {
    public static void main(String[] args) throws IOException {
        System.out.println("Seid gegrüßt");

        MongoDBConnectionHandler connectionHandler = new MongoDBConnectionHandler();
        if (connectionHandler.getDatabase() == null) {
            System.out.println("Datenbankverbindung falsch");
        }
        MongoDBDataManager dataManager = new MongoDBDataManager(connectionHandler);
        if (dataManager.getDatabase() == null) {
            System.out.println("Datamanager falsch");
        }
        AbgeordnetenImport abgeordnetenImport = new AbgeordnetenImport();
        Set<AbgeordnetenImpl> abgeordnetenSet = null;
        try {
            abgeordnetenSet = abgeordnetenImport.importAbgeordnete();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        if (abgeordnetenSet.isEmpty()) {
            System.out.println("import falsch");
        }
        dataManager.addAbgeordnete(abgeordnetenSet);
        connectionHandler.getAbgeordnetenCollection();
        if (connectionHandler.getAbgeordnetenCollection() == null) {
            System.out.println("Collection fehlt");
        }
        long anzahlAbgeordneter = dataManager.countDocs("abgeordnete", new Document());
        System.out.println("Abgeordneten Anzahl in collection: " + anzahlAbgeordneter);
        connectionHandler.close();
    }
}

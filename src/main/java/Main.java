import data.impl.AbgeordnetenImpl;
import data.importing.AbgeordnetenImport;

import database.MongoDBDataManager;
import helper.rest.RestHandler;
import database.MongoDBConnectionHandler;
import database.MongoDBDataManager;
import com.mongodb.client.model.Filters;
import org.bson.Document;
import org.bson.conversions.Bson;

import java.io.IOException;
import java.util.Set;
import java.util.stream.Collectors;

public class Main {
    public static void main(String[] args) throws IOException {

        System.out.println("Seid gegrüßt");
        MongoDBConnectionHandler connectionHandler = new MongoDBConnectionHandler();
        MongoDBDataManager dataManager = new MongoDBDataManager(connectionHandler);

//        AbgeordnetenImport abgeordnetenImport = new AbgeordnetenImport();
//        Set<AbgeordnetenImpl> abgeordnetenSet = null;
//        try {
//            abgeordnetenSet = abgeordnetenImport.importAbgeordnete();
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//        if (abgeordnetenSet.isEmpty()) {
//            System.out.println("import falsch");
//        }
//        connectionHandler.getAbgeordnetenCollection();
//        if (connectionHandler.getAbgeordnetenCollection() == null) {
//            System.out.println("Collection fehlt");
//        }
//        long anzahlAbgeordneter = dataManager.countDocs("abgeordnete", new Document());
//        System.out.println("Abgeordneten Anzahl in collection: " + anzahlAbgeordneter);
//        connectionHandler.close();

        //Testing REST--------------------------------------------------------------------------------------------------
        RestHandler restHandler = new RestHandler();
        System.out.println("Visit Web Server through: http://localhost:8080/home");
        System.out.println("Visit the login page through: http://localhost:8080/login");


        connectionHandler.getAbgeordnetenCollection();
        try {
            restHandler.init(dataManager);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }


    }
}

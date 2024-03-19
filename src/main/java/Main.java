import com.mongodb.client.MongoCollection;
import data.impl.AbgeordnetenImpl;
import data.impl.SitzungImpl;
import data.importing.AbgeordnetenImport;

import database.MongoDBDataManager;
import helper.rest.RestHandler;
import database.MongoDBConnectionHandler;
import database.MongoDBDataManager;
import com.mongodb.client.model.Filters;
import org.apache.tools.ant.taskdefs.optional.extension.LibFileSet;
import org.bson.Document;
import org.bson.conversions.Bson;

import javax.print.Doc;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class Main {
    public static void main(String[] args) throws IOException {

        System.out.println("Seid gegrüßt");
        MongoDBConnectionHandler connectionHandler = new MongoDBConnectionHandler();
        MongoDBDataManager dataManager = new MongoDBDataManager(connectionHandler);

        connectionHandler.getAbgeordnetenCollection();
        if (connectionHandler.getAbgeordnetenCollection() == null) {
            System.out.println("Collection fehlt");
        }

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

        // Features
        Document[] features = {
                new Document("featureName", "CREATE_PROTOCOL").append("description", "Allows creating new parliamentary protocols."),
                new Document("featureName", "EDIT_PROTOCOL").append("description", "Allows editing existing parliamentary protocols."),
                new Document("featureName", "ASSIGN_SPEAKER").append("description", "Allows assigning speakers to speeches."),
                new Document("featureName", "MANAGE_USERS").append("description", "Allows creating, editing, and deleting users."),
                new Document("featureName", "MANAGE_RIGHTS").append("description", "Allows the administration of rights and features."),
                new Document("featureName", "EDIT_SPEECH").append("description", "Allows editing speeches."),
                new Document("featureName", "CREATE_DEPUTY").append("description", "Allows creating new deputies.")
        };

        // Role-Features
        Document[] roleFeatures = {
                new Document("role", "ADMIN").append("features", Arrays.asList("CREATE_PROTOCOL", "EDIT_PROTOCOL", "ASSIGN_SPEAKER", "MANAGE_USERS", "MANAGE_RIGHTS", "EDIT_SPEECH", "CREATE_DEPUTY")),
                new Document("role", "MANAGER").append("features", Arrays.asList("CREATE_PROTOCOL", "EDIT_PROTOCOL", "ASSIGN_SPEAKER", "EDIT_SPEECH", "CREATE_DEPUTY"))
        };

        // Hochladen der Dokumente in die Collections
        uploadDocuments(dataManager.getDatabase().getCollection("features"), Arrays.asList(features));
        uploadDocuments(dataManager.getDatabase().getCollection("role_features"), Arrays.asList(roleFeatures));

        System.out.println("Features und Role-Features wurden erfolgreich hochgeladen.");
    }

    private static void uploadDocuments(MongoCollection<Document> collection, java.util.List<Document> documents) {
        collection.insertMany(documents);
    }
}


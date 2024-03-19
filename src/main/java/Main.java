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
import java.util.List;
import java.util.Map;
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


    }
}

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import data.impl.AbgeordnetenImpl;
import database.MongoDBConnectionHandler;
import database.MongoDBDataManager;
import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateException;
import org.bson.BsonDocument;
import org.bson.Document;
import org.bson.conversions.Bson;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Writer;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class TestLatexExport {
    public static Configuration cf = Configuration.getDefaultConfiguration();

    public static void main(String[] args) throws IOException, TemplateException {
        System.out.println("Hello World");
        MongoDBConnectionHandler connectionHandler = new MongoDBConnectionHandler();
        MongoDBDataManager dataManager = new MongoDBDataManager(connectionHandler);

        MongoCollection<Document> meineAbgeordneten = connectionHandler.getAbgeordnetenCollection();
        MongoCursor<Document> cursor = meineAbgeordneten.find().iterator();
        try {
            while (cursor.hasNext()) {
                Document doc = cursor.next();
                System.out.println(doc); // Prints the document as a JSON String
                AbgeordnetenImpl abi2 = new AbgeordnetenImpl(doc);
                System.out.println(abi2.getHighestPriorityUrl());
            }
        } finally {
            cursor.close(); // Important: Close the cursor when done
        }

        System.out.println("BSON-Filter-Test----------------------------------------");
        Bson filter = BsonDocument.parse("{ ID: { $eq: '11004894' } }");
        List<Document> reducedCollection = dataManager.findDocs("Abgeordnete", filter);
        AbgeordnetenImpl testAbgeordneter = new AbgeordnetenImpl(reducedCollection.stream().findFirst().get());
        System.out.println("Size of reduced collection: " + reducedCollection.size());
        for (Document dAbgeordneter: reducedCollection){
            AbgeordnetenImpl abi = new AbgeordnetenImpl(dAbgeordneter);
            System.out.println("ID: " + abi.getId());
            System.out.println("Name: " + abi.getName());
            System.out.println("Vorame: " + abi.getVorname());
            System.out.println("Bild-Url: " + abi.getHighestPriorityUrl());
        }


        System.out.println("Test für Abgeordneter Latex Template-------------------------------------------------------");
        System.out.println("Test für Abgeordneter Latex Template-------------------------------------------------------");
        System.out.println("Test für Abgeordneter Latex Template-------------------------------------------------------");


        testAbgeordneter.toTex();


        System.out.println("Test für erstes Latex Template-------------------------------------------------------");
        System.out.println("Test für erstes Latex Template-------------------------------------------------------");
        System.out.println("Test für erstes Latex Template-------------------------------------------------------");

        Map<String, Object> testData = new HashMap<>();
        testData.put("title", "A Detailed Report");
        testData.put("author", "Jane Doe");
        testData.put("content", "This section contains content generated in Java.");

        cf.setDirectoryForTemplateLoading(new File("src/main/resources/templates/"));
        Template template = cf.getTemplate("latextemplatetest.ftl");

        Writer out = new FileWriter(new File("src/main/resources/templates/output","output.tex"));
        template.process(testData, out);
        out.flush();



    }
}

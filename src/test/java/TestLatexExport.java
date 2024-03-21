import com.mongodb.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import com.mongodb.client.MongoDatabase;
import data.impl.SitzungImpl;
import database.MongoDBConnectionHandler;
import freemarker.template.TemplateException;
import latex.LatexExporter;
import org.bson.Document;


import java.io.*;
import java.util.ArrayList;
import java.util.List;

import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Updates.set;


public class TestLatexExport {

    public static void main(String[] args) throws IOException, TemplateException {
        //Note: output can be found at src/main/resources/templates/output
        // Pictures in same folder as file while compiling !!!!!!!!!!!! - requirement
        LatexExporter myLatex = new LatexExporter();
        myLatex.toTextOneSitzung(20, 155);
        myLatex.toTexAllSitzungen();

//    //Update Database with this:
//        MongoDBConnectionHandler dbHandler = new MongoDBConnectionHandler(); // Initialize your MongoDBConnectionHandler
//        updateDocumentsWithTotalSentiment(dbHandler);
//        System.out.println("Update process completed.");


    }

    public static void updateDocumentsWithTotalSentiment(MongoDBConnectionHandler dbHandler) {
        MongoCollection<Document> mainCollection = dbHandler.getDatabase().getCollection("Copy_of_Reden"); // Adjust if you have a different method to access the collection
        MongoCollection<Document> nlpCollection = dbHandler.nlpAbramiDataNewCollection; // Direct access or use a getter method

        // Iterate over the nlp_abrami_data_new collection
        for (Document nlpDocument : nlpCollection.find()) {
            String id = nlpDocument.getString("ID");
            String totalSentiment = nlpDocument.getString("TotalSentiment"); // TotalSentiment as String

            // Update the corresponding document in the main collection
            mainCollection.updateOne(eq("ID", id), set("TotalSentiment", totalSentiment));
        }
    }

}

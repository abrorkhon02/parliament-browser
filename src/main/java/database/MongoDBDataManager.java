package database;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
<<<<<<< HEAD
import data.api.MongoDBDataManagerInterface;
=======
import com.mongodb.client.model.Filters;
import implementations.AbgeordnetenImpl;
import implementations.RedeImpl;
import implementations.TagesordnungImpl;
import interfaces.MongoDBDataManagerInterface;
>>>>>>> 382a912 (MongoDBManager: Einige der Add Methoden implementiert und nötige Änderungen an den Klassen vorgenommen)
import org.bson.Document;
import org.bson.conversions.Bson;

import javax.print.Doc;
import java.util.*;

public class MongoDBDataManager implements MongoDBDataManagerInterface {

    private final MongoDBConnectionHandler connectionHandler;
    private final MongoDatabase database;

    /**
     * Konstruktor, der eine Verbindung zur MongoDB-Datenbank herstellt und die Datenbank initialisiert.
     *
     * @param properties Die Konfigurationseigenschaften für die Datenbankverbindung.
     */
    public MongoDBDataManager(Properties properties) {
        this.connectionHandler = new MongoDBConnectionHandler();
        this.database = this.connectionHandler.getDatabase();
    }

    /**
     * Gibt die MongoDatabase-Instanz zurück, um Operationen auszuführen.
     *
     * @return Die MongoDatabase-Instanz.
     */
    public MongoDatabase getDatabase() {
        return database;
    }

    /**
     * Schließt die Verbindung zur MongoDB-Datenbank.
     */
    public void closeConnection() {
        this.connectionHandler.close();
    }

    @Override
    public void addAbgeordnete(Set<AbgeordnetenImpl> abgeordnetenSet) {

        MongoCollection<Document> abgeordnetenCollection = connectionHandler.getAbgeordnetenCollection();

        List<Document> fehlendeAbgeordneteDocs = new ArrayList<>();
        for (AbgeordnetenImpl abgeordneter : abgeordnetenSet) {
            Object abgeordnetenId = abgeordneter.getId();
            long count = abgeordnetenCollection.countDocuments(Filters.eq("ID", abgeordnetenId));
            if (count == 0) {
                Document abgeordneterDoc = abgeordneter.toDoc();
                fehlendeAbgeordneteDocs.add(abgeordneterDoc);
            }
        }

        if (!fehlendeAbgeordneteDocs.isEmpty()) {
            abgeordnetenCollection.insertMany(fehlendeAbgeordneteDocs);
        }
    }

    @Override
    public void addTagesordnung(Set<TagesordnungImpl> tagesordnungenSet) {

        MongoCollection<Document> tagesordnungenCollection = connectionHandler.getTagesordnungenCollection();

        List<Document> fehlendeTagesordnungenDocs = new ArrayList<>();
        for (TagesordnungImpl tagesordnung : tagesordnungenSet) {
            Date datum = tagesordnung.getDate();
            long count = tagesordnungenCollection.countDocuments(Filters.eq("Datum", datum));
            if (count == 0) {
                Document tagesordnungDoc = tagesordnung.toDoc();
                fehlendeTagesordnungenDocs.add(tagesordnungDoc);
            }
        }

        if (!fehlendeTagesordnungenDocs.isEmpty()) {
            tagesordnungenCollection.insertMany(fehlendeTagesordnungenDocs);
        }

    }

    @Override
    public void addRede(Set<RedeImpl> redenSet) {

        MongoCollection<Document> redeCollection = connectionHandler.getRedeCollection();

        List<Document> fehlendeRedenDocs = new ArrayList<>();
        for (RedeImpl rede : redenSet) {
            Object redeId = rede.getId();
            long count = redeCollection.countDocuments(Filters.eq("ID", redeId));
            if (count == 0) {
                Document redeDoc = rede.toDoc();
                fehlendeRedenDocs.add(redeDoc);
            }
        }

        if (!fehlendeRedenDocs.isEmpty()) {
            redeCollection.insertMany(fehlendeRedenDocs);
        }
    }

    //@Override
    //public void addNLPResult(Document nlpResult) {}


    @Override
    public long countDocuments(String collectionName, Bson filter) {
        MongoCollection<Document> collection = database.getCollection(collectionName);
        return collection.countDocuments(filter);
    }
}

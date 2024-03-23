package database;

import com.mongodb.MongoClient;
import com.mongodb.MongoCredential;
import com.mongodb.ServerAddress;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

import javax.print.Doc;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.List;
import java.util.Properties;

/**
 * Connection handler für die Mongo Datenbank. Liest die relevanten Verbindungsinfos aus der ConfigFile.txt aus dem
 * Resource Ordner ein.
 */
public class MongoDBConnectionHandler {

    public MongoCollection<Document> abgeordneteCollection;
    public MongoCollection<Document> redeCollection;
    public MongoCollection<Document> nlpCollection;
    public MongoCollection<Document> tagesordnungenCollection;
    public MongoCollection<Document> tagesordnungPunkteCollection;
    public MongoCollection<Document> sitzungenCollection;
    public MongoCollection<Document> kommentareCollection;
    public MongoCollection<Document> userCollection;
    public MongoCollection<Document> abramiDataCollection;
    public MongoCollection<Document> nlpAbramiDataNewCollection;
    private MongoClient mongoClient;
    private MongoDatabase database;

    /**
     * Konstruktor für die MongoDBConnection. Liest die Daten für die Datenbank aus einer Datei "ConfigFile.txt"
     * ein und stellt mit diesen Informationen eine Verbindung zur Datenbank her. Initialisiert außerdem die
     * Collections für die Objekte.
     */
    public MongoDBConnectionHandler() {

        Properties connectionInfo = new Properties();

        try (FileInputStream inputInfo = new FileInputStream("./src/main/resources/database_config/ConfigFile.txt")) {
            connectionInfo.load(inputInfo);

            String hostName = connectionInfo.getProperty("remote_host");
            String databaseName = connectionInfo.getProperty("remote_database");
            String userName = connectionInfo.getProperty("remote_user");
            String password = connectionInfo.getProperty("remote_password");
            int port = Integer.parseInt(connectionInfo.getProperty("remote_port"));

            MongoCredential credential = MongoCredential.createCredential(userName, databaseName,
                    password.toCharArray());

            this.mongoClient = new MongoClient(new ServerAddress(hostName, port), List.of(credential));
            this.database = this.mongoClient.getDatabase(databaseName);

            this.abgeordneteCollection = database.getCollection("Abgeordnete_Test");
            this.redeCollection = database.getCollection("Reden");
            this.nlpCollection = database.getCollection("NLPResults");
            this.tagesordnungenCollection = database.getCollection("Tagesordnungen");
            this.tagesordnungPunkteCollection = database.getCollection("Tagesordnungspunkte");
            this.sitzungenCollection = database.getCollection("Sitzungen");
            this.kommentareCollection = database.getCollection("Kommentare");
            this.userCollection = database.getCollection("users");
            this.abramiDataCollection = database.getCollection("AbramiData");
            this.nlpAbramiDataNewCollection = database.getCollection("nlp_abrami_data_new");

        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

    /**
     * Schließt die Verbindung zur MongoDB-Datenbank.
     */
    public void close() {
        if (mongoClient != null) {
            mongoClient.close();
        }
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
     * Getter für die Abgeordnetencollection
     *
     * @return die Collection für die Abgeordneten
     */
    public MongoCollection<Document> getAbgeordnetenCollection() {
        return this.abgeordneteCollection;
    }


    /**
     * Getter für die Redecolelction
     *
     * @return die Collection für die Reden
     */
    public MongoCollection<Document> getRedeCollection() {
        return this.redeCollection;
    }


    /**
     * Getter für die NLPCollection
     *
     * @return NLPCollection
     */
    public MongoCollection<Document> getNlpCollection() {
        return  this.nlpCollection;
    }

    /**
     * Getter für die TagesordnungCollection
     *
     * @return TagesordnungCollection
     */
    public MongoCollection<Document> getTagesordnungenCollection() {
        return  this.tagesordnungenCollection;
    }

    /**
     * Getter für die TagesordnungCollection
     *
     * @return TagesordnungCollection
     */
    public MongoCollection<Document> getTagesordnungPunkteCollection() {
        return  this.tagesordnungPunkteCollection;
    }


    /**
     * Ruft die Collection von Benutzerdokumenten aus der MongoDB.
     * Diese Methode gibt die Collection zurück, die die Benutzerdaten enthält.
     * @author Abrorkhon Azimov
     *
     * @return Die MongoCollection von Benutzerdokumenten.
     */
    public MongoCollection<Document> getUserCollection() {
        return this.userCollection;
    }

    /**
     * Getter für die AbramiDataCollection
     *
     * @return AbramiDataCollection
     */
    public MongoCollection<Document> getAbramiDataCollection() {
        return  this.abramiDataCollection;
    }

    /**
     * Getter für die SitzungenCollection
     *
     * @return Sitzungencollection
     */
    public MongoCollection<Document> getSitzungenCollection() {
        return this.sitzungenCollection;
    }

    /**
     * Getter für die nlpAbramiDataNewCollection
     *
     * @return nlpAbramiDataNewCollection
     */
    public MongoCollection<Document> getNlpAbramiDataNewCollection() {
        return  this.nlpAbramiDataNewCollection;
    }
}
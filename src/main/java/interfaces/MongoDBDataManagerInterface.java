package interfaces;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.bson.conversions.Bson;

public interface MongoDBDataManagerInterface {

    /**
     * Gibt die MongoDatabase-Instanz zurück, um Operationen auf der Datenbank auszuführen.
     *
     * @return Die Instanz von MongoDatabase, die für Datenbankoperationen verwendet wird.
     */
    MongoDatabase getDatabase();

    /**
     * Schließt die Verbindung zur MongoDB-Datenbank.
     */
    void closeConnection();

    /**
     * Fügt einen neuen Abgeordneten zur entsprechenden Collection hinzu.
     *
     * @param abgeordneter Das Dokument, das den Abgeordneten repräsentiert.
     */
    void addAbgeordneter(Document abgeordneter);

    /**
     * Fügt eine neue Tagesordnung zur entsprechenden Collection hinzu.
     *
     * @param tagesordnung Das Dokument, das die Tagesordnung repräsentiert.
     */
    void addTagesordnung(Document tagesordnung);

    /**
     * Fügt eine neue Rede zur entsprechenden Collection hinzu.
     *
     * @param rede Das Dokument, das die Rede repräsentiert.
     */
    void addRede(Document rede);

    /**
     * Fügt ein neues NLP-Ergebnis zur entsprechenden Collection hinzu.
     *
     * @param nlpResult Das Dokument, das das NLP-Ergebnis repräsentiert.
     */
    void addNLPResult(Document nlpResult);

    /**
     * Gibt die Collection von Abgeordneten zurück.
     *
     * @return Die MongoCollection für Abgeordnete.
     */
    MongoCollection<Document> getAbgeordnetenCollection();

    /**
     * Gibt die Collection von Tagesordnungen zurück.
     *
     * @return Die MongoCollection für Tagesordnungen.
     */
    MongoCollection<Document> getTagesordnungenCollection();

    /**
     * Gibt die Collection von Reden zurück.
     *
     * @return Die MongoCollection für Reden.
     */
    MongoCollection<Document> getRedenCollection();

    /**
     * Gibt die Collection von NLP-Ergebnissen zurück.
     *
     * @return Die MongoCollection für NLP-Ergebnisse.
     */
    MongoCollection<Document> getNLPResultsCollection();

    /**
     * Zählt die Anzahl der Dokumente in einer Collection, die einem bestimmten Filter entsprechen.
     *
     * @param collectionName Der Name der Collection.
     * @param filter Der Filter für die Zählung.
     * @return Die Anzahl der Dokumente, die den Filterkriterien entsprechen.
     */
    int countDocuments(String collectionName, Bson filter);
}

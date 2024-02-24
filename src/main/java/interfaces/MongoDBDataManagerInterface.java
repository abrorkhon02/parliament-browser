package interfaces;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import implementations.AbgeordnetenImpl;
import implementations.RedeImpl;
import implementations.TagesordnungImpl;
import org.bson.Document;
import org.bson.conversions.Bson;

import java.util.Set;

public interface MongoDBDataManagerInterface {

    /**
     * Fügt einen neuen Abgeordneten zur entsprechenden Collection hinzu.
     *
     * @param abgeordnetenSet Das Dokument, das den Abgeordneten repräsentiert.
     */
    void addAbgeordnete(Set<AbgeordnetenImpl> abgeordnetenSet);

    /**
     * Fügt eine neue Tagesordnung zur entsprechenden Collection hinzu.
     *
     * @param tagesordnungenSet Das Dokument, das die Tagesordnung repräsentiert.
     */
    void addTagesordnung(Set<TagesordnungImpl> tagesordnungenSet);

    /**
     * Fügt eine neue Rede zur entsprechenden Collection hinzu.
     *
     * @param redenSet Das Dokument, das die Rede repräsentiert.
     */
    void addRede(Set<RedeImpl> redenSet);

    /**
     * Fügt ein neues NLP-Ergebnis zur entsprechenden Collection hinzu.
     *
     * @param nlpResult Das Dokument, das das NLP-Ergebnis repräsentiert.
     */
    //void addNLPResult(Set<> nlpResult);

    /**
     * Zählt die Anzahl der Dokumente in einer Collection, die einem bestimmten Filter entsprechen.
     *
     * @param collectionName Der Name der Collection.
     * @param filter Der Filter für die Zählung.
     * @return Die Anzahl der Dokumente, die den Filterkriterien entsprechen.
     */
    long countDocuments(String collectionName, Bson filter);
}

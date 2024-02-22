package database;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import interfaces.MongoDBDataManagerInterface;
import org.bson.Document;
import org.bson.conversions.Bson;

public class MongoDBDataManager implements MongoDBDataManagerInterface {

    @Override
    public MongoDatabase getDatabase() {
        return null;
    }

    @Override
    public void closeConnection() {

    }

    @Override
    public void addAbgeordneter(Document abgeordneter) {

    }

    @Override
    public void addTagesordnung(Document tagesordnung) {

    }

    @Override
    public void addRede(Document rede) {

    }

    @Override
    public void addNLPResult(Document nlpResult) {

    }

    @Override
    public MongoCollection<Document> getAbgeordnetenCollection() {
        return null;
    }

    @Override
    public MongoCollection<Document> getTagesordnungenCollection() {
        return null;
    }

    @Override
    public MongoCollection<Document> getRedenCollection() {
        return null;
    }

    @Override
    public MongoCollection<Document> getNLPResultsCollection() {
        return null;
    }

    @Override
    public int countDocuments(String collectionName, Bson filter) {
        return 0;
    }
}

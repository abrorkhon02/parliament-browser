package database;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;
import data.api.MongoDBDataManagerInterface;
import com.mongodb.client.model.Filters;
import data.impl.AbgeordnetenImpl;
import data.impl.KommentarImpl;
import data.impl.RedeImpl;
import data.impl.TagesordnungImpl;
import data.impl.UserImpl;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.texttechnologylab.project.data.Rede;

import javax.print.Doc;
import org.bson.types.ObjectId;
import org.mindrot.jbcrypt.BCrypt;
import java.util.*;

public class MongoDBDataManager implements MongoDBDataManagerInterface {

    private final MongoDBConnectionHandler connectionHandler;
    private final MongoDatabase database;

    /**
     * Konstruktor, der eine Verbindung zur MongoDB-Datenbank herstellt und die Datenbank initialisiert.
     */
    public MongoDBDataManager(MongoDBConnectionHandler connectionHandler) {
        this.connectionHandler = connectionHandler;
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
            String abgeordnetenId = abgeordneter.getId();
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

    /*
    @Override
    public void addNLPResult(Document nlpResult) {
    }
     */

    @Override
    public long countDocs(String collectionName, Bson filter) {
        MongoCollection<Document> collection = database.getCollection(collectionName);
        return collection.countDocuments(filter);
    }

    /**
     * Zum Auslesen eines oder mehrerer gesuchter Einträge aus der DB
     *
     * @param collectionName Name der Collection mit dem Doc
     * @param filter Filter um die gewünschten Einträge herauszusuchen
     * @return Liste der gesuchten Docs
     */
    public List<Document> findDocs(String collectionName, Bson filter) {
        MongoCollection<Document> collection = database.getCollection(collectionName);
        return collection.find(filter).into(new ArrayList<>());
    }

    /**
     * Updaten eines Docs aus mit dem gegebenen Filter
     *
     * @param collectionName Name der Collection mit dem Doc
     * @param filter Filter um den gewünschten Eintrag zu finden
     * @param updateData was an dem Doc geändert werden soll
     * @return das geupdatete Doc
     */
    public UpdateResult updateDoc(String collectionName, Bson filter, Bson updateData) {
        MongoCollection<Document> collection = database.getCollection(collectionName);
        return collection.updateOne(filter, updateData);
    }

    /**
     * Löschen eines Docs mit dem gegebenen Filter
     *
     * @param collectionName Name der Collection mit dem Doc
     * @param filter Filter um den gewünschten Eintrag zu finden
     * @return Ergebnis des Löschens
     */
    public DeleteResult deleteDoc(String collectionName, Bson filter) {
        MongoCollection<Document> collection = database.getCollection(collectionName);
        return collection.deleteOne(filter);
    }

    public List<KommentarImpl> fetchSomeComments(int limit) {
        List<KommentarImpl> commentsList = new ArrayList<>();
        MongoCollection<Document> collection = database.getCollection("Kommentare");
        for (Document doc : collection.find().limit(limit)) {
            KommentarImpl comment = new KommentarImpl(doc);
            commentsList.add(comment);
        }
        return commentsList;
    }

    public List<RedeImpl> fetchSomeSpeeches(int limit) {
        List<RedeImpl> speechesList = new ArrayList<>();
        MongoCollection<Document> collection = database.getCollection("Reden");
        for (Document doc : collection.find().limit(limit)) {
            RedeImpl speech = new RedeImpl(doc);
            speechesList.add(speech);
        }
        return speechesList;
        }
    /**
     * Authentifiziert einen Benutzer anhand von Login und Passwort.
     *
     * @param login    Der Login des Benutzers, die zur Authentifizierung verwendet wird.
     * @param password Das Passwort des Benutzers für die Authentifizierung.
     * @return True, wenn die Authentifizierung erfolgreich ist, sonst False.
     * @author Abrorkhon Azimov
     */
    public boolean authenticateUser(String login, String password) {
        MongoCollection<Document> users = connectionHandler.getUserCollection();
        Document user = users.find(Filters.eq("login", login)).first();
        if (user != null) {
            String storedPasswordHash = user.getString("passwordHash");
            return BCrypt.checkpw(password, storedPasswordHash);
        }
        return false;
    }

    public String getUserRole(String login) {
        MongoCollection<Document> users = connectionHandler.getUserCollection();
        Document user = users.find(Filters.eq("login", login)).first();
        if (user != null) {
            return user.getString("role");
        }
        return null;
    }

    /**
     * Erstellt einen neuen Benutzer mit einem gehashten Passwort und speichert ihn in der Datenbank.
     *
     * @param login    Der Login des Benutzers.
     * @param password Das Passwort des Benutzers.
     */

    public boolean createUser(String login, String password, String role) {
        MongoCollection<Document> userCollection = connectionHandler.getUserCollection();
        Document existingUser = userCollection.find(Filters.eq("login", login)).first();
        if (existingUser == null) {
            String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());
            Document newUser = new Document("login", login)
                    .append("passwordHash", hashedPassword)
                    .append("role", role.toUpperCase());
            userCollection.insertOne(newUser);
            return true;
        } else {
            return false;
        }
    }

    public boolean changeUserPassword(String login, String currentPassword, String newPassword) {
        MongoCollection<Document> users = connectionHandler.getUserCollection();
        Document user = users.find(Filters.eq("login", login)).first();

        if (user != null) {
            String storedPasswordHash = user.getString("passwordHash");
            if (BCrypt.checkpw(currentPassword, storedPasswordHash)) {
                String newHashedPassword = BCrypt.hashpw(newPassword, BCrypt.gensalt());
                Bson updateOperation = Updates.set("passwordHash", newHashedPassword);
                UpdateResult updateResult = users.updateOne(Filters.eq("login", login), updateOperation);
                return updateResult.wasAcknowledged() && updateResult.getModifiedCount() > 0;
            }
        }
        return false;
    }

    public List<UserImpl> getAllUsers() {
        MongoCollection<Document> usersCollection = connectionHandler.getUserCollection();
        List<UserImpl> userList = new ArrayList<>();

        for (Document userDoc : usersCollection.find()) {
            UserImpl user = new UserImpl(
                    userDoc.get("_id").toString(),
                    userDoc.getString("login"),
                    userDoc.getString("passwordHash"),
                    userDoc.getString("role")
            );
            userList.add(user);
        }
        return userList;
    }


    public boolean addUser(String login, String password, String role) {
        MongoCollection<Document> usersCollection = connectionHandler.getUserCollection();
        if (usersCollection.find(Filters.eq("login", login)).first() != null) {
            return false;
        }

        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());
        Document newUser = new Document("login", login)
                .append("passwordHash", hashedPassword)
                .append("role", role.toUpperCase());
        usersCollection.insertOne(newUser);
        return true;
    }

    public boolean updateUser(String userId, String login, String password, String role) {
        MongoCollection<Document> usersCollection = connectionHandler.getUserCollection();
        Document userToUpdate = usersCollection.find(Filters.eq("_id", new ObjectId(userId))).first();
        if (userToUpdate == null) {
            return false;
        }

        String hashedPassword = password != null && !password.isEmpty() ? BCrypt.hashpw(password, BCrypt.gensalt()) : userToUpdate.getString("passwordHash");

        Bson updates = Updates.combine(
                Updates.set("login", login),
                Updates.set("passwordHash", hashedPassword),
                Updates.set("role", role.toUpperCase())
        );
        UpdateResult result = usersCollection.updateOne(Filters.eq("_id", new ObjectId(userId)), updates);
        return result.getModifiedCount() > 0;
    }

    public boolean deleteUser(String userId) {
        MongoCollection<Document> usersCollection = connectionHandler.getUserCollection();
        DeleteResult result = usersCollection.deleteOne(Filters.eq("_id", new ObjectId(userId)));
        return result.getDeletedCount() > 0;
    }
}

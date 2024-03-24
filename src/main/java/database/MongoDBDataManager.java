package database;
import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;
import data.api.MongoDBDataManagerInterface;
import com.mongodb.client.model.Filters;
import data.impl.*;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;
import org.mindrot.jbcrypt.BCrypt;
import java.util.*;

/**
 * Datamanager für unsere Datenbank
 * @author Noah Stein
 * @author Abrorkon Azimov
 */
public class MongoDBDataManager implements MongoDBDataManagerInterface {

    private final MongoDBConnectionHandler connectionHandler;
    private final MongoDatabase database;

    /**
     * Konstruktor, der eine Verbindung zur MongoDB-Datenbank herstellt und die Datenbank initialisiert.
     * @author Noah Stein
     */
    public MongoDBDataManager(MongoDBConnectionHandler connectionHandler) {
        this.connectionHandler = connectionHandler;
        this.database = this.connectionHandler.getDatabase();
    }

    /**
     * Gibt die MongoDatabase-Instanz zurück, um Operationen auszuführen.
     *
     * @return Die MongoDatabase-Instanz.
     * @author Noah Stein
     */
    public MongoDatabase getDatabase() {
        return database;
    }

    /**
     * Schließt die Verbindung zur MongoDB-Datenbank.
     * @author Noah Stein
     */
    public void closeConnection() {
        this.connectionHandler.close();
    }


    /**
     * Löscht eine spezifische Collection aus der MongoDB-Datenbank.
     *
     * @param collectionName Der Name der Collection, die gelöscht werden soll.
     */
    public void dropCollection(String collectionName) {
        MongoDatabase database = this.connectionHandler.getDatabase();
        MongoCollection<Document> collection = database.getCollection(collectionName);

        if (collection != null) {
            database.getCollection(collectionName).drop();
            System.out.println("Collection '" + collectionName + "' erfolgreich gelöscht.");
        } else {
            System.out.println("Collection '" + collectionName + "' existiert nicht und kann daher nicht gelöscht werden.");
        }
    }

    /**
     * Ruft alle Rollen mit ihren zugehörigen Features aus der Datenbank ab.
     *
     * @return Eine Liste von RoleFeaturesImpl-Objekten, die Rollen und zugehörige Features enthalten
     *
     * @author Abrorkhon Azimov
     */
    public List<RoleFeaturesImpl> getRolesWithFeatures() {
        MongoCollection<Document> roleFeaturesCollection = database.getCollection("role_features");
        List<Document> documents = roleFeaturesCollection.find().into(new ArrayList<>());

        List<RoleFeaturesImpl> rolesWithFeatures = new ArrayList<>();
        for (Document doc : documents) {
            RoleFeaturesImpl roleFeatures = new RoleFeaturesImpl();
            roleFeatures.setRole(doc.getString("role"));
            roleFeatures.setFeatures(doc.getList("features", String.class));
            rolesWithFeatures.add(roleFeatures);
        }
        return rolesWithFeatures;
    }

    /**
     * Ruft die Features für eine bestimmte Rolle aus der Datenbank ab.
     *
     * @param role Die Rolle, für die Features abgerufen werden sollen
     * @return Eine Liste von Features für die angegebene Rolle, oder eine leere Liste, wenn keine Features gefunden wurden
     *
     * @author Abrorkhon Azimov
     */
    public List<String> getFeaturesForRole(String role) {
        MongoCollection<Document> roleFeaturesCollection = database.getCollection("role_features");
        Document roleDoc = roleFeaturesCollection.find(Filters.eq("role", role)).first();

        if (roleDoc != null && roleDoc.containsKey("features")) {
            return roleDoc.getList("features", String.class);
        } else {
            return Collections.emptyList();
        }
    }

    /**
     * Ruft alle Features aus der Datenbank ab.
     *
     * @return Eine Liste von FeaturesImpl-Objekten, die alle Features und ihre Beschreibungen enthalten
     *
     * @author Abrorkhon Azimov
     */
    public List<FeaturesImpl> getAllFeatures() {
        MongoCollection<Document> featuresCollection = database.getCollection("features");
        List<FeaturesImpl> featureList = new ArrayList<>();

        FindIterable<Document> documents = featuresCollection.find();
        for (Document doc : documents) {
            String featureName = doc.getString("featureName");
            String description = doc.getString("description");
            FeaturesImpl feature = new FeaturesImpl(featureName, description);
            featureList.add(feature);
        }

        return featureList;
    }

    /**
     * Fügt eine Reihe von Abgeordneten zur Datenbank hinzu, wenn sie nicht bereits vorhanden sind.
     *
     * @param abgeordnetenSet Eine Menge von Abgeordneten, die hinzugefügt werden sollen
     */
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

    /**
     * Fügt eine Reihe von Tagesordnungen zur Datenbank hinzu, wenn sie nicht bereits vorhanden sind.
     *
     * @param tagesordnungenSet Eine Menge von Tagesordnungen, die hinzugefügt werden sollen
     */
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

    /**
     * Fügt eine Reihe von Reden zur Datenbank hinzu, wenn sie nicht bereits vorhanden sind.
     *
     * @param redenSet Eine Menge von Reden, die hinzugefügt werden sollen
     */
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

    /**
     * Adder für die Sitzungen zu DB
     *
     * @param sitzungenList Liste der Sitzungen die hinzugefügt werden sollen
     */
    public void addSitzungen(List<SitzungImpl> sitzungenList) {
        MongoCollection<Document> sitzungenCollection = connectionHandler.getSitzungenCollection();

        List<Document> fehlendeSitzungenDocs = new ArrayList<>();
        for (SitzungImpl sitzung : sitzungenList) {
            Integer sitzungsnummer = sitzung.getSitzungsnummer();
            long count = sitzungenCollection.countDocuments(Filters.eq("sitzungsNr", sitzungsnummer));
            if (count == 0) {
                Document sitzungDoc = sitzung.toDoc();
                fehlendeSitzungenDocs.add(sitzungDoc);
            }
        }

        if (!fehlendeSitzungenDocs.isEmpty()) {
            sitzungenCollection.insertMany(fehlendeSitzungenDocs);
        }
    }

    /**
     * Aktualisiert den Text einer Rede anhand der Rede-ID.
     *
     * @param redeId      Die ID der Rede, deren Text aktualisiert werden soll
     * @param updatedText Der aktualisierte Text der Rede
     * @return True, wenn die Aktualisierung erfolgreich war, sonst False
     *
     * @author Abrorkhon Azimov
     */
    public boolean updateSpeechTextById(String redeId, String updatedText) {
        MongoCollection<Document> redenCollection = database.getCollection("Reden");
        Bson filter = Filters.eq("ID", redeId);
        Bson updateOperation = Updates.set("TextWithComments", updatedText);
        try {
            UpdateResult result = redenCollection.updateOne(filter, updateOperation);
            return result.wasAcknowledged() && result.getModifiedCount() > 0;
        } catch (Exception e) {
            System.err.println("An error occurred while updating the speech text: " + e.getMessage());
            return false;
        }
    }

    /**
     * Erstellt eine neue Rede in der Datenbank.
     *
     * @param ID                  Die ID der Rede
     * @param rednerID            Die ID des Redners
     * @param datum               Das Datum der Rede
     * @param text                Der Text der Rede
     * @param textWithComments    Der Text der Rede mit Kommentaren
     * @param sitzungsnummer      Die Sitzungsnummer der Rede
     * @param wahlperiode         Die Wahlperiode der Rede
     * @param tagesordnungspunkt  Der Tagesordnungspunkt der Rede
     * @param kommentare          Eine Liste von Kommentaren zur Rede
     * @return True, wenn die Rede erfolgreich erstellt wurde, sonst False
     *
     * @author Abrorkhon Azimov
     */
    public boolean createNewSpeech(String ID, String rednerID, Date datum, String text, String textWithComments, int sitzungsnummer, int wahlperiode, String tagesordnungspunkt, List<String> kommentare) {
        MongoCollection<Document> redenCollection = database.getCollection("Reden");
        Document newSpeechDocument = new Document()
                .append("ID", ID)
                .append("RednerID", rednerID)
                .append("Datum", datum)
                .append("Text", text)
                .append("TextWithComments", textWithComments)
                .append("sitzungsnummer", sitzungsnummer)
                .append("wahlperiode", wahlperiode)
                .append("tagesordnungspunkt", tagesordnungspunkt)
                .append("kommentare", kommentare);

        try {
            redenCollection.insertOne(newSpeechDocument);
            return true;
        } catch (Exception e) {
            System.err.println("An error occurred while creating a new speech: " + e.getMessage());
            return false;
        }
    }

    /**
     * Zählt die Dokumente in einer bestimmten Sammlung, die einem Filter entsprechen.
     *
     * @param collectionName Der Name der Sammlung, in der die Dokumente gezählt werden sollen
     * @param filter         Der Filter, der angewendet werden soll
     * @return Die Anzahl der Dokumente, die dem Filter entsprechen
     *
     * @author Noah Stein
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
     * @author Noah Stein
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
     * @author Noah Stein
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
     * @author Noah Stein
     */
    public DeleteResult deleteDoc(String collectionName, Bson filter) {
        MongoCollection<Document> collection = database.getCollection(collectionName);
        return collection.deleteOne(filter);
    }

    /**
     * Methode zum fetchen einer bestimmten Anzahl an Kommentaren aus der DB, zu Testzwecken
     * @param limit Anzahl der Kommentare
     * @return Liste der Instanzen
     * @author Noah Stein
     */
    public List<KommentarImpl> fetchSomeComments(int limit) {
        List<KommentarImpl> commentsList = new ArrayList<>();
        MongoCollection<Document> collection = database.getCollection("Kommentare");
        for (Document doc : collection.find().limit(limit)) {
            KommentarImpl comment = new KommentarImpl(doc);
            commentsList.add(comment);
        }
        return commentsList;
    }

    /**
     * Methode zum fetchen einer bestimmten Anzahl an Reden aus der DB, zu Testzwecken
     * @param limit Anzahl der Reden
     * @return Liste der Instanzen
     * @author Noah Stein
     */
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

    /**
     * Gibt die Benutzerrolle für den angegebenen Benutzernamen zurück.
     *
     * @param login der Benutzername
     * @return die Benutzerrolle oder null, wenn der Benutzer nicht gefunden wurde
     * @author Abrorkhon Azimov
     */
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
     * @author Abrorkhon Azimov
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

    /**
     * Ändert das Passwort des Benutzers mit dem angegebenen Benutzernamen, falls das aktuelle Passwort korrekt ist.
     *
     * @param login           der Benutzername
     * @param currentPassword das aktuelle Passwort des Benutzers
     * @param newPassword     das neue Passwort des Benutzers
     * @author Abrorkhon Azimov
     * @return true, wenn das Passwort erfolgreich geändert wurde, sonst false
     * @see BCrypt#checkpw(CharSequence, String)
     * @see BCrypt#hashpw(CharSequence, String)
     * @see MongoCollection
     * @see Document
     * @see Bson
     * @see UpdateResult
     */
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

    /**
     * Gibt eine Liste aller Benutzer zurück.
     * @author Abrorkhon Azimov
     * @return eine Liste von Benutzerobjekten
     * @see MongoCollection
     * @see Document
     * @see UserImpl
     */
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

    /**
     * Fügt einen neuen Benutzer hinzu, falls der Benutzername noch nicht existiert.
     *
     * @param login    der Benutzername des neuen Benutzers
     * @param password das Passwort des neuen Benutzers
     * @param role     die Rolle des neuen Benutzers
     * @author Abrorkhon Azimov
     * @return true, wenn der Benutzer erfolgreich hinzugefügt wurde, sonst false
     * @see MongoCollection
     * @see Document
     * @see BCrypt#hashpw(CharSequence, String)
     */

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

    /**
     * Aktualisiert die Informationen eines vorhandenen Benutzers.
     *
     * @param userId   die ID des zu aktualisierenden Benutzers
     * @param login    der neue Benutzername des Benutzers
     * @param password das neue Passwort des Benutzers
     * @param role     die neue Rolle des Benutzers
     * @author Abrorkhon Azimov
     * @return true, wenn der Benutzer erfolgreich aktualisiert wurde, sonst false
     * @see MongoCollection
     * @see Document
     * @see Bson
     * @see UpdateResult
     */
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

    /**
     * Löscht den Benutzer mit der angegebenen ID.
     *
     * @param userId die ID des zu löschenden Benutzers
     * @author Abrorkhon Azimov
     * @return true, wenn der Benutzer erfolgreich gelöscht wurde, sonst false
     * @see MongoCollection
     * @see DeleteResult
     */
    public boolean deleteUser(String userId) {
        MongoCollection<Document> usersCollection = connectionHandler.getUserCollection();
        DeleteResult result = usersCollection.deleteOne(Filters.eq("_id", new ObjectId(userId)));
        return result.getDeletedCount() > 0;
    }

    /**
     * Holt alle Sitzungen einer bestimmten Wahlperiode
     *
     * @param wahlperiode gewünschte WP
     * @return Liste der Sitzugnen aus der WP
     * @author Noah Stein
     */
    public List<Document> getSitzungenByWahlperiode(int wahlperiode) {
        MongoCollection<Document> sitzungenCollection = database.getCollection("Sitzungen");
        return sitzungenCollection.find(Filters.eq("wahlPeriode", wahlperiode)).into(new ArrayList<>());
    }

    /**
     * Holt alle Reden aus einer bestimmten Sitzung
     *
     * @param sitzungsnummer gewünschte Sitzung
     * @return Liste der Reden
     * @author Noah Stein
     */
    public List<Document> getRedenBySitzung(int sitzungsnummer) {
        MongoCollection<Document> redeCollection = database.getCollection("Reden");
        return redeCollection.find(Filters.eq("sitzungsnummer", sitzungsnummer)).into(new ArrayList<>());
    }

    /**
     * Rede in der DB anhand ihrer ID finden
     *
     * @param redeId ID der Rede
     * @return Rededokument
     * @author Noah Stein
     */
    public Document getRedeById(String redeId) {
        MongoCollection<Document> redenCollection = database.getCollection("Reden");
        Document rede = redenCollection.find(new Document("ID", redeId)).first();
        if (rede == null) {
            System.out.println("Keine Rede mit dieser ID gefunden");
        }
        return rede;
    }

    /**
     * Getter für die Sitzungen
     *
     * @return Liste der SItzungen
     * @author Noah Stein
     */
    public List<Document> getSitzungen() {
        MongoCollection<Document> sitzungenCollection = database.getCollection("Sitzungen");
        List<Document> sitzungenDocsList = new ArrayList<>();
        sitzungenCollection.find().into(sitzungenDocsList);
        return sitzungenDocsList;
    }

    /**
     * Unterteilt die Rede in Kommentare und Redetext
     *
     * @param redeMitKommentaren Voller Redetext
     * @return Liste von Maps mit Rede oder Kommentar als key
     * @author Noah Stein
     */
    public List<Map<String, String>> parseRedeMitKommentaren(String redeMitKommentaren) {
        List<Map<String, String>> parsedRede = new ArrayList<>();
        String[] segments = redeMitKommentaren.split("<comment>|</comment>");
        for (String segment : segments) {
            Map<String, String> entry = new HashMap<>();
            if ((segment.startsWith("(") || segment.startsWith("[")) && (segment.endsWith(")") || segment.endsWith("]"))) {
                entry.put("Kommentar", segment);
            } else {
                entry.put("Redetext", segment);
            }
            parsedRede.add(entry);
        }
        return parsedRede;
    }

    /**
     * Sucht den entsprechenden Abgeordneten anhand seiner ID
     * @param abgeordnetenId Id des gesuchten
     * @return Document des abgeordneten
     * @author Noah Stein
     */
    public Document getAbgeordneterById(String abgeordnetenId) {
        MongoCollection<Document> abgeordnetenCollection = database.getCollection("Abgeordnete");
        Document abgeordneter = abgeordnetenCollection.find(new Document("ID", abgeordnetenId)).first();
        if (abgeordneter == null) {
            System.out.println("Kein Abgeordneter mit dieser ID gefunden");
        }
        return abgeordneter;
    }

    /**
     * Sucht die entsprechenden NLP Daten für die redeId
     * @param redeId  id der rede
     * @return Document der Daten
     * @author Noah Stein
     */
    public List<Map<String, Object>> getNLPSentencesById(String redeId) {
        MongoCollection<Document> nlpCollection = database.getCollection("nlp_abrami_data_new");
        Document nlpData = nlpCollection.find(new Document("ID", redeId)).first();
        List<Map<String, Object>> sentencesSentimentList = new ArrayList<>();

        if (nlpData != null) {
            List<Document> sentences = (List<Document>) nlpData.get("Sentences");
            for (Document sentence : sentences) {
                Map<String, Object> sentenceMap = new HashMap<>();
                sentenceMap.put("Sentence", sentence.getString("Sentence"));
                sentenceMap.put("Sentiment", sentence.getString("Sentiment"));
                sentencesSentimentList.add(sentenceMap);
            }
        }
        return sentencesSentimentList;
    }

    /**
     * Getter für das TotalSentiment einer Rede
     * @param redeId die id der Rede die gesucht wird
     * @return Sentimentwert
     * @author Noah Stein
     */
    public String getTotalSentiment(String redeId) {
        MongoCollection<Document> nlpCollection = database.getCollection("nlp_abrami_data_new");
        Document nlpData = nlpCollection.find(new Document("ID", redeId)).first();

        if (nlpData != null) {
            return nlpData.getString("TotalSentiment");
        }
        return null;
    }
}

package helper;

import com.mongodb.client.MongoCollection;
import database.MongoDBDataManager;
import org.bson.Document;
import spark.Request;
import spark.Session;

import java.util.Collections;
import java.util.List;

import static com.mongodb.client.model.Filters.eq;

/**
 * RoleChecker ist eine Hilfsklasse zur Überprüfung von Rollen und Features eines Benutzers.
 *
 * Diese Klasse stellt Methoden bereit, um zu überprüfen, ob ein Benutzer eine bestimmte Rolle hat
 * oder über ein bestimmtes Feature verfügt.
 *
 * @author Abrorkhon Azimov
 */
public class RoleChecker {

    private static MongoDBDataManager dataManager;


    /**
     * Initialisiert den RoleChecker mit dem Datenmanager.
     *
     * @param dataManager Der Datenmanager für die Datenbankverbindung
     */
    public static void init(MongoDBDataManager dataManager) {
        RoleChecker.dataManager = dataManager;
    }

    /**
     * Überprüft, ob ein Benutzer eine bestimmte Rolle hat.
     *
     * @param req  Der HTTP-Request
     * @param role Die zu überprüfende Rolle
     * @return true, wenn der Benutzer die Rolle hat, andernfalls false
     */
    public static boolean hasRole(Request req, String role) {
        Session session = req.session(false);
        if (session != null) {
            String sessionRole = session.attribute("role");
            return role.equalsIgnoreCase(sessionRole);
        }
        System.out.println("Session is null or role not found.");
        return false;
    }

    /**
     * Überprüft, ob ein Benutzer ein bestimmtes Feature hat.
     *
     * @param req         Der HTTP-Request
     * @param featureName Der Name des zu überprüfenden Features
     * @return true, wenn der Benutzer das Feature hat, andernfalls false
     */
    public static boolean hasFeature(Request req, String featureName) {
        Session session = req.session(false);
        if (session != null && dataManager != null) {
            String userRole = session.attribute("role");
            List<String> roleFeatures = getRoleFeatures(userRole);
            return roleFeatures.contains(featureName.toUpperCase());
        }
        System.out.println("Session is null, role not found, or dataManager not initialized.");
        return false;
    }

    /**
     * Ruft die Features für eine bestimmte Rolle aus der Datenbank ab.
     *
     * @param roleName Der Name der Rolle
     * @return Die Liste der Features für die Rolle
     */
    private static List<String> getRoleFeatures(String roleName) {
        if (roleName == null || dataManager == null) {
            return Collections.emptyList();
        }
        MongoCollection<Document> roleFeaturesCollection = dataManager.getDatabase().getCollection("role_features");
        Document roleDoc = roleFeaturesCollection.find(eq("role", roleName.toUpperCase())).first();
        if (roleDoc != null) {
            return roleDoc.getList("features", String.class);
        }
        return Collections.emptyList();
    }
}

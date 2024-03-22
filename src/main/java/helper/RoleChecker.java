package helper;

import com.mongodb.client.MongoCollection;
import database.MongoDBDataManager;
import org.bson.Document;
import spark.Request;
import spark.Session;

import java.util.Collections;
import java.util.List;

import static com.mongodb.client.model.Filters.eq;

public class RoleChecker {

    private static MongoDBDataManager dataManager;

    public static void init(MongoDBDataManager dataManager) {
        RoleChecker.dataManager = dataManager;
    }

    public static boolean hasRole(Request req, String role) {
        Session session = req.session(false);
        if (session != null) {
            String sessionRole = session.attribute("role");
            return role.equalsIgnoreCase(sessionRole);
        }
        System.out.println("Session is null or role not found.");
        return false;
    }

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

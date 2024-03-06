package helper;

import data.types.UserRole;
import spark.Request;
import spark.Session;

import static spark.Spark.halt;

public class RoleChecker {

    public static boolean hasRole(Request req, UserRole role) {
        Session session = req.session(false);
        if (session != null) {
            String sessionRole = session.attribute("role");
            System.out.println("Current session role: " + role.name() + " AND " + sessionRole);
            return role.name().equals(sessionRole.toUpperCase());
        }
        System.out.println("Session is null or role not found.");
        return false;
    }

    public static void ensureRole(Request req, UserRole role, String path) {
        if (!hasRole(req, role)) {
            halt(403, "Access Denied");
        }
    }
}

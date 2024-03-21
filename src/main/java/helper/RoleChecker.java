package helper;

import data.types.UserRole;
import spark.Request;
import spark.Session;

import static spark.Spark.halt;

/**
 * Hilfsklasse zum Überprüfen von Benutzerrollen.
 * @author Abrorkhon Azimov
 */
public class RoleChecker {

    /**
     * Überprüft, ob die aktuelle Sitzung die angegebene Rolle hat.
     *
     * @param req  das Spark Request-Objekt
     * @param role die zu überprüfende UserRole
     * @return true, wenn die aktuelle Sitzung die angegebene Rolle hat, sonst false
     */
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


}

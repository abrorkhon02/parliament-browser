package data.api;

/**
 * Eine Schnittstelle, die Methoden für den Zugriff auf Benutzerdaten definiert.
 *
 * @author Abrorkhon Azimov
 */
public interface UserInterface {

    /**
     * Gibt den Benutzernamen zurück.
     * @return Der Benutzername.
     */
    String getLogin();

    /**
     * Legt den Benutzernamen fest.
     *
     * @param login Der zu setzende Benutzername.
     */
    void setLogin(String login);

    /**
     * Gibt den Passwort-Hash zurück.
     *
     * @return Der Passwort-Hash.
     */
    String getPasswordHash();

    /**
     * Legt den Passwort-Hash fest.
     *
     * @param passwordHash Der zu setzende Passwort-Hash.
     */
    void setPasswordHash(String passwordHash);

    /**
     * Gibt die Rolle des Benutzers zurück.
     *
     * @return Die Rolle des Benutzers.
     */
    String getRole();

    /**
     * Legt die Rolle des Benutzers fest.
     *
     * @param role Die zu setzende Rolle des Benutzers.
     */
    void setRole(String role);

}
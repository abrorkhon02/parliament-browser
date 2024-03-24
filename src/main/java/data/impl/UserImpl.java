package data.impl;

import data.api.UserInterface;

import java.util.HashSet;
import java.util.Set;

/**
 * Implementierung der Benutzerschnittstelle für Benutzerinformationen.
 *
 * Diese Klasse enthält die Details eines Benutzers, einschließlich ID, Login, Passwort-Hash und Rolle.
 * Sie ermöglicht auch das Hinzufügen und Entfernen von Features für den Benutzer.
 *
 * @author Abrorkhon Azimov
 */
public class UserImpl implements UserInterface {
    private String _id;
    private String login;
    private String passwordHash;
    private String role;

    /**
     * Konstruktor für die UserImpl-Klasse.
     *
     * @param _id          Die ID des Benutzers
     * @param login        Der Benutzername des Benutzers
     * @param passwordHash Der Passwort-Hash des Benutzers
     * @param role         Die Rolle des Benutzers
     */
    public UserImpl(String _id, String login, String passwordHash, String role) {
        this._id = _id;
        this.login = login;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    /**
     * Gibt die ID des Benutzers zurück.
     *
     * @return Die ID des Benutzers
     */
    public String getId() {
        return _id;
    }

    /**
     * Setzt die ID des Benutzers.
     *
     * @param _id Die neue ID des Benutzers
     */
    public void setId(String _id) {
        this._id = _id;
    }

    /**
     * Gibt den Login-Namen des Benutzers zurück.
     *
     * @return Der Login-Name des Benutzers
     */
    @Override
    public String getLogin() {
        return login;
    }

    /**
     * Setzt den Login-Namen des Benutzers.
     *
     * @param login Der neue Login-Name des Benutzers
     */
    @Override
    public void setLogin(String login) {
        this.login = login;
    }

    /**
     * Gibt den Passwort-Hash des Benutzers zurück.
     *
     * @return Der Passwort-Hash des Benutzers
     */
    @Override
    public String getPasswordHash() {
        return passwordHash;
    }

    /**
     * Setzt den Passwort-Hash des Benutzers.
     *
     * @param passwordHash Der neue Passwort-Hash des Benutzers
     */
    @Override
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    /**
     * Gibt die Rolle des Benutzers zurück.
     *
     * @return Die Rolle des Benutzers
     */
    @Override
    public String getRole() {
        return role;
    }

    /**
     * Setzt die Rolle des Benutzers.
     *
     * @param role Die neue Rolle des Benutzers
     */
    @Override
    public void setRole(String role) {
        this.role = role;
    }
}
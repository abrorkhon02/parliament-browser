package data.api;

import org.bson.Document;

import java.util.Date;

/**
 * Interface für die Abgeordneten
 * @author Noah Stein
 */
public interface AbgeordneterInterface {

    /**
     * Gibt den Nachnamen des Abgeordneten zurück.
     *
     * @return Der Nachname des Abgeordneten.
     */
    String getName();

    /**
     * Gibt den Vornamen des Abgeordneten zurück.
     *
     * @return Der Vorname des Abgeordneten.
     */
    String getVorname();

    /**
     * Gibt den Ortszusatz des Abgeordneten zurück.
     *
     * @return Der Ortszusatz des Abgeordneten.
     */
    String getOrtszusatz();

    /**
     * Gibt das Adelssuffix des Abgeordneten zurück, falls vorhanden.
     *
     * @return Das Adelssuffix des Abgeordneten.
     */
    String getAdelssuffix();

    /**
     * Gibt die Anrede des Abgeordneten zurück.
     *
     * @return Die Anrede des Abgeordneten.
     */
    String getAnrede();

    /**
     * Gibt den akademischen Titel des Abgeordneten zurück, falls vorhanden.
     *
     * @return Der akademische Titel des Abgeordneten.
     */
    String getAkadTitel();

    /**
     * Gibt das Geburtsdatum des Abgeordneten zurück.
     *
     * @return Das Geburtsdatum des Abgeordneten.
     */
    Date getGeburtsDatum();

    /**
     * Gibt den Geburtsort des Abgeordneten zurück.
     *
     * @return Der Geburtsort des Abgeordneten.
     */
    String getGeburtsOrt();

    /**
     * Gibt das Sterbedatum des Abgeordneten zurück.
     * Wirft eine NullPointerException, wenn kein Sterbedatum vorhanden ist.
     *
     * @return Das Sterbedatum des Abgeordneten.
     * @throws NullPointerException wenn kein Sterbedatum vorhanden ist.
     */
    Date getSterbeDatum() throws NullPointerException;

    /**
     * Gibt das Geschlecht des Abgeordneten zurück.
     *
     * @return Das Geschlecht des Abgeordneten.
     */
    String getGeschlecht();

    /**
     * Gibt die Religion des Abgeordneten zurück, falls vorhanden.
     *
     * @return Die Religion des Abgeordneten.
     */
    String getReligion();

    /**
     * Gibt den Beruf des Abgeordneten zurück.
     *
     * @return Der Beruf des Abgeordneten.
     */
    String getBeruf();

    /**
     * Gibt die Vita des Abgeordneten zurück.
     * Wirft eine NullPointerException, wenn keine Vita vorhanden ist.
     *
     * @return Die Vita des Abgeordneten.
     * @throws NullPointerException wenn keine Vita vorhanden ist.
     */
    String getVita() throws NullPointerException;

    /**
     * Gibt die Parteizugehörigkeit des Abgeordneten zurück.
     *
     * @return Die Parteizugehörigkeit des Abgeordneten.
     */
    String getPartei();

    /**
     * Gibt ein Dokument, welches die Klasseninformationen repräsentiert zurück.
     *
     * @return Dokument mit den Attributen des Abgeordneten.
     */
    Document toDoc();
}
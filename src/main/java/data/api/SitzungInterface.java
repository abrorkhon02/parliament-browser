package data.api;
import java.sql.Time;
import java.util.Date;

/**
 * Interface für die Sitzungen
 * @author Noah Stein
 * @author Marius Kurth
 */
public interface SitzungInterface {

    /**
     * Gibt das Datum der Sitzung zurück.
     *
     * @return Das Datum der Sitzung.
     */
    Date getDate();

    /**
     * Gibt die Wahlperiode zurück.
     *
     * @return Die Wahlperiode der Sitzung.
     */
    Integer getWahlperiode();

    /**
     * Gibt die Nummer der Sitzung zurück.
     *
     * @return Die Nummer der Sitzung.
     */
    Integer getSitzungsnummer();

    /**
     * Gibt die Startzeit der Sitzung zurück.
     *
     * @return Die Startzeit der Sitzung.
     */
    Time getSitzungsstart();

    /**
     * Gibt die Endzeit der Sitzung zurück.
     *
     * @return Die Endzeit der Sitzung.
     */
    Time getSitzungsende();
}

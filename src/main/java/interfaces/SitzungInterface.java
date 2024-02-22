package interfaces;
import java.util.Date;

public interface SitzungInterface {

    /**
     * Gibt das Datum der Sitzung zurück.
     *
     * @return Das Datum der Sitzung.
     */
    Date getDate();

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
    Date getSitzungsstart();

    /**
     * Gibt die Endzeit der Sitzung zurück.
     *
     * @return Die Endzeit der Sitzung.
     */
    Date getSitzungsende();
}

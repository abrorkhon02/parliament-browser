package data.api;
import data.impl.TagesordnungspunktImpl;

import java.sql.Time;
import java.util.Date;
import java.util.List;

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

    /**
     * Gibt die Liste an Tagesordnungspunkten dieser Sitzung zurück.
     *
     * @return Liste Tagesordnungspunkte.
     */
    List<TagesordnungspunktImpl> getTagesordnungspunkte();

    /**
     * Sets die Liste an Tagesordnungspunkten dieser Sitzung.
     */
    void setTagesordnungspunkte(List<TagesordnungspunktImpl> tagesordnungspunktList);
}

package data.api;

import data.impl.TagesordnungspunktImpl;

import java.util.Date;
import java.util.List;

/**
 * Interface für die Tagesordnungen
 * @author Noah Stein
 */
public interface TagesordnungInterface {

    /**
     * Gibt die Liste der Tagesordnungspunkte zurück.
     *
     * @return Eine Liste von Tagesordnungspunkten, die zur Tagesordnung gehören.
     */
    List<TagesordnungspunktImpl> getTagesordnungspunkte();

    /**
     * Gibt das Datum der Tagesordnung zurück.
     *
     * @return Das Datum der Tagesordnung.
     */
    Date getDate();
}

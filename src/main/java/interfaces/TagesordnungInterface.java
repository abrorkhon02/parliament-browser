package interfaces;

import implementations.TagesordnungspunktImpl;

import java.util.Date;
import java.util.List;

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

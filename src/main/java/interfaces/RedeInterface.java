package interfaces;

import implementations.SitzungImpl;

import java.util.Date;

/**
 * Interface für die Reden
 */
public interface RedeInterface {

    /**
     * Gibt die ID der Rede zurück.
     *
     * @return Die ID der Rede.
     */
    Object getId();

    /**
     * Gibt den Text der Rede zurück.
     *
     * @return Der Text der Rede.
     */
    String getText();

    /**
     * Gibt die ID des Redners der Rede zurück.
     *
     * @return Die ID des Redners der Rede.
     */
    Object getRednerId();

    /**
     * Gibt die Sitzung der Rede zurück.
     *
     * @return Die Sitzung der Rede als Objekt.
     */
    SitzungImpl getSitzung();

    /**
     * Gibt das Datum der Rede zurück.
     *
     * @return Das Datum der Rede als Date-Objekt.
     */
    Date getDatum();
}

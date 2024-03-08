package data.api;

import data.impl.KommentarImpl;
import data.impl.SitzungImpl;
import data.impl.TagesordnungImpl;
import data.impl.TagesordnungspunktImpl;

import java.util.Date;
import java.util.List;

/**
 * Interface für die Reden
 * @author Noah Stein
 * @author Marius Kurth
 */
public interface RedeInterface {

    /**
     * Gibt den Tagesordnungspunkt der Rede zurück.
     *
     * @return Den Tagesordnungspunkt der Rede.
     */
    TagesordnungspunktImpl getTagesordnungspunkt();

    /**
     * Sets den Tagesordnungspunkt der Rede.
     */
    void setTagesordnungspunkt(TagesordnungspunktImpl pTagesordnungspunkt);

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
     * Gibt den Text der Rede zurück mit Kommentaren im Stil: <comment></comment>.
     *
     * @return Der Text der Rede mit Kommentaren.
     */
    String getTextWithComments();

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

    /**
     * Gibt die Kommentare der Rede zurück.
     *
     * @return Das Liste von Kommentaren.
     */
    List<KommentarImpl> getKommentare();
}

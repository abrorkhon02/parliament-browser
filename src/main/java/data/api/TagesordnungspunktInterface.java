package data.api;

import com.mongodb.client.model.geojson.LineString;
import data.impl.RedeImpl;
import data.impl.SitzungImpl;
import org.texttechnologylab.project.data.Rede;

import java.util.List;

public interface TagesordnungspunktInterface {

    /**
     * Gibt die Nummer des Tagesordnungspunktes zurück.
     * Die Nummer ist ein String, der nicht nur die tatsächliche Zahl, sondern auch die Art des Tagesordnungspunktes repräsentieren kann.
     *
     * @return Die Nummer des Tagesordnungspunktes.
     */
    Integer getNummer();

    /**
     * Gibt den Eintrag des Tagesordnungspunktes zurück.
     * Der Eintrag ist der Text, aus dem der Tagesordnungspunkt besteht.
     *
     * @return Der Text des Tagesordnungspunktes.
     */
    String getEintrag();

    /**
     * Gibt die Sitzung des Tagesordnungspunktes zurück.
     *
     * @return Die Sitzung des Tagesordnungspunktes.
     */
    SitzungImpl getSitzung();

    /**
     * Den uniquen Namen bestehend aus Eintrag und sitzungsnummer zurück.
     *
     * @return id.
     */
    String getUniqueName();

    /**
     * Gibt die im Tagesordnungspunkt behandelten Reden zurück.
     *
     * @return Der Text des Tagesordnungspunktes.
     */
    List<RedeImpl> getSpeeches();

    /**
     * Setzt die Nummer des Tagesordnungspunktes.
     * Die Nummer dient als Identifikation und kann zusätzliche Informationen über die Art des Punktes enthalten.
     *
     * @param nummer Die neue Nummer des Tagesordnungspunktes.
     */
    void setNummer(Integer nummer);

    /**
     * Setzt den Eintrag des Tagesordnungspunktes.
     * Der Eintrag enthält den tatsächlichen Text oder die Beschreibung des Tagesordnungspunktes.
     *
     * @param eintrag Der neue Text des Tagesordnungspunktes.
     */
    void setEintrag(String eintrag);
}

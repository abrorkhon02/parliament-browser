package interfaces;

public interface TagesordnungspunktInterface {

    /**
     * Gibt die Nummer des Tagesordnungspunktes zurück.
     * Die Nummer ist ein String, der nicht nur die tatsächliche Zahl, sondern auch die Art des Tagesordnungspunktes repräsentieren kann.
     *
     * @return Die Nummer des Tagesordnungspunktes.
     */
    String getNummer();

    /**
     * Gibt den Eintrag des Tagesordnungspunktes zurück.
     * Der Eintrag ist der Text, aus dem der Tagesordnungspunkt besteht.
     *
     * @return Der Text des Tagesordnungspunktes.
     */
    String getEintrag();

    /**
     * Setzt die Nummer des Tagesordnungspunktes.
     * Die Nummer dient als Identifikation und kann zusätzliche Informationen über die Art des Punktes enthalten.
     *
     * @param nummer Die neue Nummer des Tagesordnungspunktes.
     */
    void setNummer(String nummer);

    /**
     * Setzt den Eintrag des Tagesordnungspunktes.
     * Der Eintrag enthält den tatsächlichen Text oder die Beschreibung des Tagesordnungspunktes.
     *
     * @param eintrag Der neue Text des Tagesordnungspunktes.
     */
    void setEintrag(String eintrag);
}

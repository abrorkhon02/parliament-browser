package data.api;

/**
 * Interface for Kommentar.
 * @author Noah Stein
 */
public interface KommentarInterface {

    /**
     * Gibt die ID des Kommentars zurück.
     *
     * @return Die ID des Kommentars.
     */
    String getId();

    /**
     * Gibt den Text des Kommentars zurück.
     *
     * @return Der Text des Kommentars.
     */
    String getText();

    /**
     * @return Die ID des Sprechers.
     */
    String getRednerId();

    /**
     * Gibt die ID der Rede zurück, zu der der Kommentar gehört.
     *
     * @return Die ID der Rede.
     */
    String getRedeId();
}

package data.api;

import database.MongoDBDataManager;

import java.util.List;
import java.util.Map;

/**
 * Interface für den resthandler
 * @author Noah Stein
 */
public interface RestHandlerInterface {

    /**
     * Initialisiert die Datenbankverbindung und setzt Spark für die Darstellung im Browser auf.
     * Definiert Routen für die Anzeige der extrahierten Daten.
     *
     * @throws Exception bei Fehlern während der Initialisierung.
     */
    void init(MongoDBDataManager dataManager) throws Exception;

    /**
     * Konfiguriert die FreeMarker-Template-Engine für die Darstellung der Daten.
     *
     * @throws Exception bei Fehlern beim Laden der Template-Konfiguration.
     */
    void setupFreeMarker() throws Exception;

    /**
     * Extrahiert Stammdaten der Abgeordneten aus der Datenbank und bereitet sie für die Anzeige vor.
     *
     * @return Eine Liste von Maps, die die Stammdaten der Abgeordneten enthalten.
     */
    List<Map<String, Object>> getStammdaten(int page, int limit);

    /**
     * Extrahiert die Reden aus der Datenbank und bereitet sie für die Anzeige vor.
     *
     * @return Eine Liste von Maps, die die Daten der Reden enthalten.
     */
    List<Map<String, Object>> getReden();

    /**
     * Extrahiert die NLP aus der Datenbank und bereitet sie für die Anzeige vor.
     *
     * @return Eine Liste von Maps, die die Daten der NLP enthalten.
     */
    List<Map<String, Object>> getNLP();
}

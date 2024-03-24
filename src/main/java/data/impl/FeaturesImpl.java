package data.impl;


/**
 * Repräsentiert ein Feature mit einem Namen und einer Beschreibung.
 *
 * Diese Klasse wird verwendet, um einzelne Features mit ihren entsprechenden Beschreibungen zu halten.
 *
 * @author Abrorkhon Azimov
 */
public class FeaturesImpl {
    private String featureName;
    private String description;

    /**
     * Konstruktor für die Feature-Klasse.
     *
     * @param featureName  Der Name des Features
     * @param description  Die Beschreibung des Features
     */
    public FeaturesImpl(String featureName, String description) {
        this.featureName = featureName;
        this.description = description;
    }

    /**
     * Gibt den Namen des Features zurück.
     *
     * @return Der Name des Features
     */
    public String getFeatureName() {
        return featureName;
    }

    /**
     * Gibt die Beschreibung des Features zurück.
     *
     * @return Die Beschreibung des Features
     */
    public String getDescription() {
        return description;
    }

    /**
     * Setzt den Namen des Features.
     *
     * @param featureName Der neue Name des Features
     */
    public void setFeatureName(String featureName) {
        this.featureName = featureName;
    }

    /**
     * Setzt die Beschreibung des Features.
     *
     * @param description Die neue Beschreibung des Features
     */
    public void setDescription(String description) {
        this.description = description;
    }
}

package data.impl;

import java.util.List;

/**
 * Implementierung für die Zuordnung von Features zu einer bestimmten Rolle.
 *
 * Diese Klasse enthält den Namen der Rolle und die Liste der zugeordneten Features.
 *
 * @author Abrorkhon Azimov
 */
public class RoleFeaturesImpl {
    private String role;
    private List<String> features;

    /**
     * Gibt den Namen der Rolle zurück.
     *
     * @return Der Name der Rolle
     */
    public String getRole() {
        return role;
    }

    /**
     * Setzt den Namen der Rolle.
     *
     * @param role Der neue Name der Rolle
     */
    public void setRole(String role) {
        this.role = role;
    }

    /**
     * Gibt die Liste der zugeordneten Features zurück.
     *
     * @return Die Liste der zugeordneten Features
     */
    public List<String> getFeatures() {
        return features;
    }

    /**
     * Setzt die Liste der zugeordneten Features.
     *
     * @param features Die neue Liste der zugeordneten Features
     */
    public void setFeatures(List<String> features) {
        this.features = features;
    }
}
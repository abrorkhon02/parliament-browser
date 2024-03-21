package data.impl;

public class FeaturesImpl {
    private String featureName;
    private String description;

    // Constructor
    public FeaturesImpl(String featureName, String description) {
        this.featureName = featureName;
        this.description = description;
    }

    // Getters
    public String getFeatureName() {
        return featureName;
    }

    public String getDescription() {
        return description;
    }

    // Setters
    public void setFeatureName(String featureName) {
        this.featureName = featureName;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
